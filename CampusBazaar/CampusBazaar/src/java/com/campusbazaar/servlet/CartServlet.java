package com.campusbazaar.servlet;

import com.campusbazaar.auth.RoleAccess;
import com.campusbazaar.bean.CartItemBean;
import com.campusbazaar.bean.ListingBean;
import com.campusbazaar.dao.ListingDao;
import com.campusbazaar.dao.OrderDao;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "CartServlet", urlPatterns = {
    "/cart", "/cart.html", "/cart.jsp",
    "/add-to-cart", "/update-cart", "/remove-from-cart"
})
public class CartServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> getOrCreateCart(HttpSession session) {
        Object existing = session.getAttribute("cart");
        if (existing instanceof Map<?, ?>) {
            return (Map<Integer, Integer>) existing;
        }
        Map<Integer, Integer> cart = new LinkedHashMap<Integer, Integer>();
        session.setAttribute("cart", cart);
        return cart;
    }

    public static List<CartItemBean> hydrateCart(HttpSession session, int currentUserId,
            ListingDao listingDao, List<String> warnings) throws SQLException {
        List<CartItemBean> items = new ArrayList<CartItemBean>();
        if (session == null) {
            return items;
        }
        Map<Integer, Integer> cart = getOrCreateCart(session);
        Iterator<Map.Entry<Integer, Integer>> it = cart.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Integer> entry = it.next();
            Integer itemIdObj = entry.getKey();
            Integer qtyObj = entry.getValue();
            if (itemIdObj == null || qtyObj == null || qtyObj.intValue() <= 0) {
                it.remove();
                continue;
            }
            ListingBean listing = listingDao.findById(itemIdObj.intValue());
            if (listing == null || !listing.isAvailable()) {
                it.remove();
                if (warnings != null) {
                    warnings.add((listing == null ? "An item" : listing.getItemName())
                            + " is no longer available and was removed from your cart.");
                }
                continue;
            }
            if (listing.getUserID() == currentUserId) {
                it.remove();
                if (warnings != null) {
                    warnings.add(listing.getItemName()
                            + " belongs to your account and was removed from your cart.");
                }
                continue;
            }
            int qty = qtyObj.intValue();
            if (qty > listing.getQuantityAvailable()) {
                qty = listing.getQuantityAvailable();
                entry.setValue(Integer.valueOf(qty));
                if (warnings != null) {
                    warnings.add("Quantity for " + listing.getItemName()
                            + " was adjusted to available stock (" + qty + ").");
                }
            }
            CartItemBean bean = new CartItemBean();
            bean.setItemID(listing.getItemID());
            bean.setSellerID(listing.getUserID());
            bean.setItemName(listing.getItemName());
            bean.setSellerName(listing.getSellerName());
            bean.setUnitPrice(listing.getPrice().setScale(2, RoundingMode.HALF_UP));
            bean.setQuantity(qty);
            bean.setQuantityAvailable(listing.getQuantityAvailable());
            bean.setCoverBg(listing.getCoverBg());
            bean.setCoverFg(listing.getCoverFg());
            bean.setHasPhoto(listing.isHasPhoto());
            bean.setStatus(listing.getStatus());
            items.add(bean);
        }
        return items;
    }

    public static BigDecimal calculateSubtotal(List<CartItemBean> items) {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (CartItemBean item : items) {
            subtotal = subtotal.add(item.getLineTotal());
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public static int calculateTotalCount(List<CartItemBean> items) {
        int count = 0;
        for (CartItemBean item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleAccess.canBuy(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Buyer access required.");
            return;
        }
        String servletPath = request.getServletPath();
        if ("/add-to-cart".equals(servletPath)
                || "/update-cart".equals(servletPath)
                || "/remove-from-cart".equals(servletPath)) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        HttpSession session = request.getSession(false);
        Integer userId = RoleAccess.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?required=1");
            return;
        }

        ListingDao listingDao = new ListingDao();
        List<String> warnings = new ArrayList<String>();
        try {
            List<CartItemBean> items = hydrateCart(session, userId.intValue(), listingDao, warnings);
            BigDecimal subtotal = calculateSubtotal(items);
            BigDecimal shippingFee = items.isEmpty()
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : OrderDao.computeDeliveryFee("SHIPPING", subtotal);
            BigDecimal remaining = OrderDao.computeFreeShippingRemaining(subtotal);

            request.setAttribute("cartItems", items);
            request.setAttribute("itemCount", Integer.valueOf(calculateTotalCount(items)));
            request.setAttribute("subtotal", subtotal);
            request.setAttribute("shippingFee", shippingFee);
            request.setAttribute("shippingThreshold", OrderDao.FREE_SHIPPING_THRESHOLD);
            request.setAttribute("freeShippingRemaining", remaining);
            request.setAttribute("warnings", warnings);
        } catch (SQLException ex) {
            log("Unable to load cart", ex);
            request.setAttribute("cartError", "Unable to load your cart right now. Please try again.");
        }

        if ("1".equals(request.getParameter("empty"))) {
            request.setAttribute("cartError", "Add at least one item to your cart before checking out.");
        }

        request.getRequestDispatcher("/WEB-INF/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!RoleAccess.canBuy(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Buyer access required.");
            return;
        }
        Integer userId = RoleAccess.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?required=1");
            return;
        }

        HttpSession session = request.getSession(true);
        Map<Integer, Integer> cart = getOrCreateCart(session);
        String actionPath = request.getServletPath();
        int itemId = parseInt(request.getParameter("itemID"), -1);

        if (itemId <= 0) {
            session.setAttribute("cartError", "Invalid item selected.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        try {
            if ("/remove-from-cart".equals(actionPath)) {
                cart.remove(Integer.valueOf(itemId));
                session.setAttribute("cartMessage", "Item removed from your cart.");
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            ListingDao listingDao = new ListingDao();
            ListingBean listing = listingDao.findById(itemId);
            if (listing == null || !listing.isAvailable()) {
                cart.remove(Integer.valueOf(itemId));
                session.setAttribute("cartError", "This item is currently unavailable.");
                response.sendRedirect(request.getContextPath() + ("/add-to-cart".equals(actionPath) ? "/listings" : "/cart"));
                return;
            }
            if (listing.getUserID() == userId.intValue()) {
                session.setAttribute("cartError", "You cannot buy your own listing.");
                response.sendRedirect(request.getContextPath() + "/listings");
                return;
            }

            if ("/add-to-cart".equals(actionPath)) {
                int addQty = Math.max(1, parseInt(request.getParameter("quantity"), 1));
                int currentQty = cart.containsKey(Integer.valueOf(itemId))
                        ? cart.get(Integer.valueOf(itemId)).intValue() : 0;
                int nextQty = currentQty + addQty;
                if (nextQty > listing.getQuantityAvailable()) {
                    nextQty = listing.getQuantityAvailable();
                    session.setAttribute("cartMessage", listing.getItemName()
                            + " capped at available stock (" + nextQty + ").");
                } else {
                    session.setAttribute("cartMessage", listing.getItemName() + " added to your cart.");
                }
                cart.put(Integer.valueOf(itemId), Integer.valueOf(nextQty));
                if ("1".equals(request.getParameter("buyNow"))) {
                    response.sendRedirect(request.getContextPath() + "/checkout");
                } else {
                    response.sendRedirect(request.getContextPath() + "/listings");
                }
                return;
            }

            if ("/update-cart".equals(actionPath)) {
                String op = trim(request.getParameter("action"));
                int currentQty = cart.containsKey(Integer.valueOf(itemId))
                        ? cart.get(Integer.valueOf(itemId)).intValue() : 1;
                int nextQty = currentQty;
                if ("inc".equalsIgnoreCase(op)) {
                    nextQty = currentQty + 1;
                } else if ("dec".equalsIgnoreCase(op)) {
                    nextQty = currentQty - 1;
                } else {
                    nextQty = parseInt(request.getParameter("quantity"), currentQty);
                }

                if (nextQty <= 0) {
                    cart.remove(Integer.valueOf(itemId));
                    session.setAttribute("cartMessage", listing.getItemName() + " removed from your cart.");
                } else if (nextQty > listing.getQuantityAvailable()) {
                    cart.put(Integer.valueOf(itemId), Integer.valueOf(listing.getQuantityAvailable()));
                    session.setAttribute("cartError", "Only " + listing.getQuantityAvailable()
                            + " unit(s) of " + listing.getItemName() + " available.");
                } else {
                    cart.put(Integer.valueOf(itemId), Integer.valueOf(nextQty));
                }
                String returnTo = trim(request.getParameter("returnTo"));
                if ("checkout".equalsIgnoreCase(returnTo)) {
                    response.sendRedirect(request.getContextPath() + "/checkout");
                } else {
                    response.sendRedirect(request.getContextPath() + "/cart");
                }
                return;
            }

            response.sendRedirect(request.getContextPath() + "/cart");
        } catch (SQLException ex) {
            log("Cart database error", ex);
            session.setAttribute("cartError", "Unable to update cart right now. Please try again.");
            response.sendRedirect(request.getContextPath() + "/cart");
        }
    }

    private int parseInt(String value, int fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
