package com.campusbazaar.filter;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig config) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        String path = req.getServletPath();
        HttpSession session = req.getSession(false);
        boolean signedIn = session != null && session.getAttribute("userId") != null;
        boolean admin = signedIn && Boolean.TRUE.equals(session.getAttribute("isAdmin"));
        String role = signedIn && session.getAttribute("userRole") != null
                ? String.valueOf(session.getAttribute("userRole")).toUpperCase() : "";

        // Public resources and authentication endpoints remain accessible to guests.
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        boolean adminArea = path.startsWith("/admin") || path.startsWith("/admin/");
        boolean sellerArea = isSellerPage(path) || path.startsWith("/seller/")
                || isSellerAction(path);
        boolean buyerArea = isBuyerPage(path) || path.startsWith("/buyer/") || path.startsWith("/buy/")
                || isBuyerAction(path);
        boolean accountRequired = isAccountPage(path) || sellerArea || buyerArea
                || path.startsWith("/account/");

        if (adminArea) {
            if (!signedIn) {
                redirectToLogin(req, res, path);
                return;
            }
            if (!admin) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        if (accountRequired && !signedIn) {
            redirectToLogin(req, res, path);
            return;
        }

        if (signedIn && !admin) {
            if (sellerArea && !("SELLER".equals(role) || "BOTH".equals(role))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Seller access required.");
                return;
            }
            if (buyerArea && !("BUYER".equals(role) || "BOTH".equals(role))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Buyer access required.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        /* [ORIGINAL - DO NOT DELETE YET]
        return path == null || path.isEmpty() || path.equals("/")
                || path.equals("/index.html") || path.equals("/index.jsp")
                || path.equals("/listings.html") || path.equals("/listings.jsp")
                || path.equals("/login.html") || path.equals("/login.jsp")
                || path.equals("/login") || path.equals("/register") || path.equals("/logout")
                || path.equals("/session-status")
                || path.startsWith("/assets/") || path.startsWith("/css/")
                || path.startsWith("/js/") || path.startsWith("/fonts/");
        */

        // [MODIFIED] -> Allow public access to /listings servlet alongside listings.html and listings.jsp
        return path == null || path.isEmpty() || path.equals("/")
                || path.equals("/index.html") || path.equals("/index.jsp")
                || path.equals("/listings") || path.equals("/listings.html") || path.equals("/listings.jsp")
                || path.equals("/login.html") || path.equals("/login.jsp")
                || path.equals("/login") || path.equals("/register") || path.equals("/logout")
                || path.equals("/session-status")
                || path.startsWith("/assets/") || path.startsWith("/css/")
                || path.startsWith("/js/") || path.startsWith("/fonts/");
    }

    private boolean isSellerPage(String p) {
        return p.equals("/create-item.html") || p.equals("/create-item.jsp")
                || p.equals("/my-listings.html") || p.equals("/my-listings.jsp");
    }

    private boolean isBuyerPage(String p) {
        return p.equals("/cart.html") || p.equals("/cart.jsp")
                || p.equals("/checkout.html") || p.equals("/checkout.jsp")
                || p.equals("/purchase.html") || p.equals("/purchase.jsp")
                || p.equals("/order-placed.html") || p.equals("/order-placed.jsp");
    }

    private boolean isAccountPage(String p) {
        return p.equals("/profile.html") || p.equals("/profile.jsp")
                || p.equals("/chat.html") || p.equals("/chat.jsp")
                || p.equals("/trading-posts.html") || p.equals("/trading-posts.jsp");
    }

    private boolean isSellerAction(String p) {
        return p.equals("/create-item") || p.equals("/add-item")
                || p.equals("/update-item") || p.equals("/delete-item")
                || p.equals("/edit-item") || p.equals("/create-listing")
                || p.equals("/update-listing") || p.equals("/delete-listing");
    }

    private boolean isBuyerAction(String p) {
        return p.equals("/add-to-cart") || p.equals("/remove-from-cart")
                || p.equals("/place-order") || p.equals("/checkout")
                || p.equals("/add-to-collection") || p.equals("/remove-from-collection")
                || p.equals("/add-favourite") || p.equals("/remove-favourite")
                || p.equals("/orders") || p.equals("/order-history");
    }

    private void redirectToLogin(HttpServletRequest req, HttpServletResponse res, String path)
            throws IOException {
        HttpSession session = req.getSession(true);
        session.setAttribute("redirectAfterLogin", "GET".equalsIgnoreCase(req.getMethod())
                ? path : "/index.html");
        res.sendRedirect(req.getContextPath() + "/login.jsp?required=1");
    }

    @Override
    public void destroy() { }
}
