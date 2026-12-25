package com.campusbazaar.servlet;

import com.campusbazaar.auth.RoleAccess;
import com.campusbazaar.bean.CartItemBean;
import com.campusbazaar.bean.OrderSummaryBean;
import com.campusbazaar.bean.UserProfileBean;
import com.campusbazaar.dao.ListingDao;
import com.campusbazaar.dao.OrderDao;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "CheckoutServlet", urlPatterns = {
    "/checkout", "/checkout.html", "/checkout.jsp",
    "/place-order",
    "/purchase.html", "/purchase.jsp"
})
public class CheckoutServlet extends HttpServlet {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleAccess.canBuy(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Buyer access required.");
            return;
        }
        String servletPath = request.getServletPath();
        if ("/purchase.html".equals(servletPath) || "/purchase.jsp".equals(servletPath)) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }
        if ("/place-order".equals(servletPath)) {
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        HttpSession session = request.getSession(false);
        Integer userId = RoleAccess.getUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?required=1");
            return;
        }

        try {
            ListingDao listingDao = new ListingDao();
            OrderDao orderDao = new OrderDao();
            List<String> warnings = new ArrayList<String>();
            List<CartItemBean> items = CartServlet.hydrateCart(session, userId.intValue(), listingDao, warnings);
            if (items.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart?empty=1");
                return;
            }

            UserProfileBean profile = orderDao.findUserProfile(userId.intValue());
            String recipientName = profile != null ? profile.getUsername() : "";
            String contactPhone = profile != null ? profile.getPhone() : "";
            String contactEmail = profile != null ? profile.getEmail() : "";
            String address = profile != null ? profile.getAddress() : "";

            populateViewAttributes(request, items, warnings,
                    recipientName, contactPhone, contactEmail,
                    "MEETUP", address, "", "", "FPX", "");
            request.getRequestDispatcher("/WEB-INF/checkout.jsp").forward(request, response);
        } catch (SQLException ex) {
            log("Unable to load checkout page", ex);
            throw new ServletException("Unable to load checkout.", ex);
        }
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

        HttpSession session = request.getSession(false);
        String recipientName = trim(request.getParameter("recipientName"));
        String contactPhone = trim(request.getParameter("contactPhone"));
        String contactEmail = trim(request.getParameter("contactEmail"));
        String deliveryMethod = trim(request.getParameter("deliveryMethod")).toUpperCase(java.util.Locale.ENGLISH);
        String address = trim(request.getParameter("address"));
        String city = trim(request.getParameter("city"));
        String postcode = trim(request.getParameter("postcode"));
        String paymentMethod = trim(request.getParameter("paymentMethod")).toUpperCase(java.util.Locale.ENGLISH);
        String buyerNotes = trim(request.getParameter("buyerNotes"));

        try {
            ListingDao listingDao = new ListingDao();
            List<String> warnings = new ArrayList<String>();
            List<CartItemBean> items = CartServlet.hydrateCart(session, userId.intValue(), listingDao, warnings);
            if (items.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart?empty=1");
                return;
            }

            String validationError = validate(recipientName, contactPhone, contactEmail,
                    deliveryMethod, address, city, postcode, paymentMethod, buyerNotes);
            if (validationError != null) {
                request.setAttribute("checkoutError", validationError);
                populateViewAttributes(request, items, warnings,
                        recipientName, contactPhone, contactEmail,
                        deliveryMethod.isEmpty() ? "MEETUP" : deliveryMethod,
                        address, city, postcode,
                        paymentMethod.isEmpty() ? "FPX" : paymentMethod,
                        buyerNotes);
                request.getRequestDispatcher("/WEB-INF/checkout.jsp").forward(request, response);
                return;
            }

            String shippingAddress = "SHIPPING".equals(deliveryMethod)
                    ? truncate(address + ", " + postcode + " " + city, 350)
                    : "";

            Map<Integer, Integer> cartQuantities = new LinkedHashMap<Integer, Integer>();
            for (CartItemBean item : items) {
                cartQuantities.put(Integer.valueOf(item.getItemID()), Integer.valueOf(item.getQuantity()));
            }

            OrderDao orderDao = new OrderDao();
            OrderSummaryBean summary = orderDao.placeOrder(
                    userId.intValue(),
                    cartQuantities,
                    truncate(recipientName, 100),
                    truncate(contactPhone, 30),
                    truncate(contactEmail, 120),
                    deliveryMethod,
                    shippingAddress,
                    paymentMethod,
                    truncate(buyerNotes, 1000));

            session.removeAttribute("cart");
            session.setAttribute("lastOrder", summary);
            response.sendRedirect(request.getContextPath() + "/order-placed");
        } catch (IllegalStateException ex) {
            try {
                List<CartItemBean> refreshed = CartServlet.hydrateCart(
                        session, userId.intValue(), new ListingDao(), new ArrayList<String>());
                if (refreshed.isEmpty()) {
                    session.setAttribute("cartError", ex.getMessage());
                    response.sendRedirect(request.getContextPath() + "/cart");
                    return;
                }
                request.setAttribute("checkoutError", ex.getMessage());
                populateViewAttributes(request, refreshed, new ArrayList<String>(),
                        recipientName, contactPhone, contactEmail,
                        deliveryMethod.isEmpty() ? "MEETUP" : deliveryMethod,
                        address, city, postcode,
                        paymentMethod.isEmpty() ? "FPX" : paymentMethod,
                        buyerNotes);
                request.getRequestDispatcher("/WEB-INF/checkout.jsp").forward(request, response);
            } catch (SQLException sqlEx) {
                throw new ServletException("Unable to refresh checkout.", sqlEx);
            }
        } catch (SQLException ex) {
            log("Unable to place order", ex);
            throw new ServletException("Unable to place order.", ex);
        }
    }

    private String validate(String recipientName, String contactPhone, String contactEmail,
            String deliveryMethod, String address, String city, String postcode,
            String paymentMethod, String buyerNotes) {
        if (recipientName.isEmpty()) {
            return "Please enter your full name.";
        }
        if (contactPhone.isEmpty()) {
            return "Please enter a contact number.";
        }
        if (contactEmail.isEmpty() || !EMAIL_PATTERN.matcher(contactEmail).matches()) {
            return "Please enter a valid email address.";
        }
        if (!"MEETUP".equals(deliveryMethod) && !"SHIPPING".equals(deliveryMethod)) {
            return "Please select a valid delivery method.";
        }
        if ("SHIPPING".equals(deliveryMethod)) {
            if (address.isEmpty() || city.isEmpty() || postcode.isEmpty()) {
                return "Please complete your shipping address, city, and postcode.";
            }
        }
        if (!"FPX".equals(paymentMethod) && !"CARD".equals(paymentMethod) && !"MEETUP".equals(paymentMethod)) {
            return "Please select a valid payment method.";
        }
        if ("SHIPPING".equals(deliveryMethod) && "MEETUP".equals(paymentMethod)) {
            return "Pay on meetup is only available when Meet on campus is selected.";
        }
        if (buyerNotes.length() > 1000) {
            return "Notes to seller must be 1000 characters or fewer.";
        }
        return null;
    }

    private void populateViewAttributes(HttpServletRequest request, List<CartItemBean> items,
            List<String> warnings, String recipientName, String contactPhone, String contactEmail,
            String deliveryMethod, String address, String city, String postcode,
            String paymentMethod, String buyerNotes) {
        BigDecimal subtotal = CartServlet.calculateSubtotal(items);
        BigDecimal shippingFee = OrderDao.computeDeliveryFee("SHIPPING", subtotal);
        BigDecimal deliveryFee = OrderDao.computeDeliveryFee(deliveryMethod, subtotal);
        BigDecimal grandTotal = subtotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP);
        BigDecimal remaining = OrderDao.computeFreeShippingRemaining(subtotal);

        request.setAttribute("cartItems", items);
        request.setAttribute("itemCount", Integer.valueOf(CartServlet.calculateTotalCount(items)));
        request.setAttribute("warnings", warnings);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("deliveryFee", deliveryFee);
        request.setAttribute("grandTotal", grandTotal);
        request.setAttribute("shippingThreshold", OrderDao.FREE_SHIPPING_THRESHOLD);
        request.setAttribute("freeShippingRemaining", remaining);

        request.setAttribute("recipientName", recipientName);
        request.setAttribute("contactPhone", contactPhone);
        request.setAttribute("contactEmail", contactEmail);
        request.setAttribute("deliveryMethod", deliveryMethod);
        request.setAttribute("address", address);
        request.setAttribute("city", city);
        request.setAttribute("postcode", postcode);
        request.setAttribute("paymentMethod", paymentMethod);
        request.setAttribute("buyerNotes", buyerNotes);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String truncate(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }
}
