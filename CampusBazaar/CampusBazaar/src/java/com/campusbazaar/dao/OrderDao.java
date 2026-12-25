package com.campusbazaar.dao;

import com.campusbazaar.bean.CartItemBean;
import com.campusbazaar.bean.OrderSummaryBean;
import com.campusbazaar.bean.UserProfileBean;
import com.campusbazaar.util.DBConnection;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderDao {
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("8.00");
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("100.00");

    public static BigDecimal computeDeliveryFee(String deliveryMethod, BigDecimal subtotal) {
        if ("SHIPPING".equalsIgnoreCase(deliveryMethod)) {
            BigDecimal safeSubtotal = subtotal == null ? BigDecimal.ZERO : subtotal;
            if (safeSubtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return SHIPPING_FEE;
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal computeFreeShippingRemaining(BigDecimal subtotal) {
        BigDecimal safeSubtotal = subtotal == null ? BigDecimal.ZERO : subtotal;
        BigDecimal diff = FREE_SHIPPING_THRESHOLD.subtract(safeSubtotal);
        if (diff.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return diff.setScale(2, RoundingMode.HALF_UP);
    }

    public UserProfileBean findUserProfile(int userId) throws SQLException {
        String sql = "SELECT userID, username, userEmail, userAddress, userPhoneNum, userRole, accountStatus "
                + "FROM Users WHERE userID = ?";
        try (Connection con = DBConnection.createConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserProfileBean bean = new UserProfileBean();
                    bean.setUserID(rs.getInt("userID"));
                    bean.setUsername(rs.getString("username"));
                    bean.setEmail(rs.getString("userEmail"));
                    bean.setAddress(rs.getString("userAddress"));
                    bean.setPhone(rs.getString("userPhoneNum"));
                    bean.setRole(rs.getString("userRole"));
                    bean.setStatus(rs.getString("accountStatus"));
                    return bean;
                }
            }
        }
        return null;
    }

    public OrderSummaryBean placeOrder(
            int buyerUserId,
            Map<Integer, Integer> cartQuantities,
            String recipientName,
            String contactPhone,
            String contactEmail,
            String deliveryMethod,
            String shippingAddress,
            String paymentMethod,
            String buyerNotes) throws SQLException, IllegalStateException {

        if (cartQuantities == null || cartQuantities.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }

        List<Integer> itemIds = new ArrayList<Integer>(cartQuantities.keySet());
        Collections.sort(itemIds);

        String selectSql = "SELECT p.itemID, p.userID, u.username AS sellerName, u.accountStatus AS sellerStatus, "
                + "p.itemName, p.price, p.quantityAvailable, p.status, p.coverBg, p.coverFg, p.hasPhoto "
                + "FROM PrelovedItem p "
                + "JOIN Users u ON p.userID = u.userID "
                + "WHERE p.itemID = ?";

        String decrementSql = "UPDATE PrelovedItem "
                + "SET quantityAvailable = quantityAvailable - ?, "
                + "status = CASE WHEN quantityAvailable - ? <= 0 THEN 'SOLD' ELSE status END "
                + "WHERE itemID = ? AND UPPER(status) = 'AVAILABLE' AND quantityAvailable >= ?";

        String insertOrderSql = "INSERT INTO Orders "
                + "(itemID, userID, quantity, totalAmount, orderGroup, deliveryMethod, paymentMethod, "
                + "recipientName, contactPhone, contactEmail, shippingAddress, deliveryFee, buyerNotes, orderStatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PLACED')";

        String orderGroup = "CB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        List<CartItemBean> purchasedItems = new ArrayList<CartItemBean>();
        List<Integer> orderIds = new ArrayList<Integer>();
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        Connection con = DBConnection.createConnection();
        try {
            con.setAutoCommit(false);

            for (Integer itemIdObj : itemIds) {
                if (itemIdObj == null) {
                    continue;
                }
                int itemId = itemIdObj.intValue();
                Integer qtyObj = cartQuantities.get(itemIdObj);
                int qty = qtyObj == null ? 0 : qtyObj.intValue();
                if (qty <= 0) {
                    throw new IllegalStateException("Invalid item quantity in cart.");
                }

                CartItemBean item = loadItemForOrder(con, selectSql, itemId);
                if (item == null) {
                    throw new IllegalStateException("One of the items in your cart no longer exists.");
                }
                if (item.getSellerID() == buyerUserId) {
                    throw new IllegalStateException("You cannot purchase your own listing: " + item.getItemName());
                }
                if (!"AVAILABLE".equalsIgnoreCase(item.getStatus()) || item.getQuantityAvailable() < qty) {
                    throw new IllegalStateException("Insufficient stock for " + item.getItemName()
                            + " (" + item.getQuantityAvailable() + " left).");
                }

                try (PreparedStatement decPs = con.prepareStatement(decrementSql)) {
                    decPs.setInt(1, qty);
                    decPs.setInt(2, qty);
                    decPs.setInt(3, itemId);
                    decPs.setInt(4, qty);
                    int updated = decPs.executeUpdate();
                    if (updated != 1) {
                        throw new IllegalStateException("Stock changed for " + item.getItemName()
                                + ". Please review your cart and try again.");
                    }
                }

                item.setQuantity(qty);
                BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(qty))
                        .setScale(2, RoundingMode.HALF_UP);
                subtotal = subtotal.add(lineTotal);
                purchasedItems.add(item);
            }

            if (purchasedItems.isEmpty()) {
                throw new IllegalStateException("Your cart is empty.");
            }

            BigDecimal deliveryFee = computeDeliveryFee(deliveryMethod, subtotal);
            BigDecimal grandTotal = subtotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP);

            for (int i = 0; i < purchasedItems.size(); i++) {
                CartItemBean item = purchasedItems.get(i);
                BigDecimal lineTotal = item.getLineTotal().setScale(2, RoundingMode.HALF_UP);
                BigDecimal rowFee = (i == 0) ? deliveryFee : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

                try (PreparedStatement insPs = con.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    insPs.setInt(1, item.getItemID());
                    insPs.setInt(2, buyerUserId);
                    insPs.setInt(3, item.getQuantity());
                    insPs.setBigDecimal(4, lineTotal);
                    insPs.setString(5, orderGroup);
                    insPs.setString(6, deliveryMethod);
                    insPs.setString(7, paymentMethod);
                    insPs.setString(8, recipientName);
                    insPs.setString(9, contactPhone);
                    insPs.setString(10, contactEmail);
                    insPs.setString(11, shippingAddress);
                    insPs.setBigDecimal(12, rowFee);
                    insPs.setString(13, buyerNotes);
                    insPs.executeUpdate();

                    try (ResultSet keys = insPs.getGeneratedKeys()) {
                        if (keys.next()) {
                            orderIds.add(Integer.valueOf(keys.getInt(1)));
                        }
                    }
                }
            }

            con.commit();

            OrderSummaryBean summary = new OrderSummaryBean();
            summary.setOrderGroup(orderGroup);
            summary.setOrderIDs(orderIds);
            summary.setItems(purchasedItems);
            summary.setSubtotal(subtotal);
            summary.setDeliveryFee(deliveryFee);
            summary.setGrandTotal(grandTotal);
            summary.setDeliveryMethod(deliveryMethod);
            summary.setPaymentMethod(paymentMethod);
            summary.setRecipientName(recipientName);
            summary.setContactPhone(contactPhone);
            summary.setContactEmail(contactEmail);
            summary.setShippingAddress(shippingAddress);
            summary.setBuyerNotes(buyerNotes);
            summary.setDatePurchased(new Date());
            return summary;
        } catch (SQLException ex) {
            rollbackQuietly(con);
            throw ex;
        } catch (RuntimeException ex) {
            rollbackQuietly(con);
            throw ex;
        } finally {
            closeQuietly(con);
        }
    }

    private CartItemBean loadItemForOrder(Connection con, String selectSql, int itemId)
            throws SQLException, IllegalStateException {
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String sellerStatus = rs.getString("sellerStatus");
                if (sellerStatus == null || !"ACTIVE".equalsIgnoreCase(sellerStatus.trim())) {
                    throw new IllegalStateException("Seller for " + rs.getString("itemName") + " is not active.");
                }
                CartItemBean item = new CartItemBean();
                item.setItemID(rs.getInt("itemID"));
                item.setSellerID(rs.getInt("userID"));
                item.setSellerName(rs.getString("sellerName"));
                item.setItemName(rs.getString("itemName"));
                item.setUnitPrice(rs.getBigDecimal("price").setScale(2, RoundingMode.HALF_UP));
                item.setQuantityAvailable(rs.getInt("quantityAvailable"));
                item.setStatus(rs.getString("status"));
                String bg = rs.getString("coverBg");
                String fg = rs.getString("coverFg");
                item.setCoverBg(bg == null || bg.trim().isEmpty() ? "#1f3b34" : bg);
                item.setCoverFg(fg == null || fg.trim().isEmpty() ? "#ffffff" : fg);
                item.setHasPhoto(rs.getShort("hasPhoto") == 1);
                return item;
            }
        }
    }

    private void rollbackQuietly(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignored) { }
        }
    }

    private void closeQuietly(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignored) { }
            try {
                con.close();
            } catch (SQLException ignored) { }
        }
    }
}
