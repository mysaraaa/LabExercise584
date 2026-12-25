package com.campusbazaar.filter;

import com.campusbazaar.auth.RoleAccess;
import java.io.IOException;
import java.util.Locale;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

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

        String combined = buildCombinedPath(req);
        String path = normalizePath(combined);

        // Public resources and authentication endpoints remain accessible to guests.
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        boolean signedIn = RoleAccess.isSignedIn(req);
        boolean adminArea = isAdminPath(path);
        boolean sellerArea = isSellerPath(path);
        boolean buyerArea = isBuyerPath(path);
        boolean accountArea = isAccountPath(path);

        if (adminArea) {
            if (!signedIn) {
                redirectToLogin(req, res, combined);
                return;
            }
            if (!RoleAccess.canAccessAdmin(req)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        if (sellerArea) {
            if (!signedIn) {
                redirectToLogin(req, res, combined);
                return;
            }
            if (!RoleAccess.canSell(req)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Seller access required.");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        if (buyerArea) {
            if (!signedIn) {
                redirectToLogin(req, res, combined);
                return;
            }
            if (!RoleAccess.canBuy(req)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Buyer access required.");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        if (accountArea) {
            if (!signedIn) {
                redirectToLogin(req, res, combined);
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // Default-deny for any other non-public path to prevent case or extension bypasses.
        if (!signedIn) {
            redirectToLogin(req, res, combined);
            return;
        }

        chain.doFilter(request, response);
    }

    public static boolean canRoleAccessPath(String role, boolean admin, String targetPath) {
        if (targetPath == null || targetPath.trim().isEmpty()) {
            return false;
        }
        String trimmed = targetPath.trim();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.indexOf(':') >= 0) {
            return false;
        }
        int queryIdx = trimmed.indexOf('?');
        String pathOnly = queryIdx >= 0 ? trimmed.substring(0, queryIdx) : trimmed;
        int hashIdx = pathOnly.indexOf('#');
        if (hashIdx >= 0) {
            pathOnly = pathOnly.substring(0, hashIdx);
        }
        String path = normalizePath(pathOnly);

        if (isPublicPath(path)) {
            return true;
        }
        if (isAdminPath(path)) {
            return admin;
        }
        if (isSellerPath(path)) {
            return RoleAccess.canSellRole(role, admin);
        }
        if (isBuyerPath(path)) {
            return RoleAccess.canBuyRole(role, admin);
        }
        if (isAccountPath(path)) {
            return true;
        }
        return !admin;
    }

    private static String buildCombinedPath(HttpServletRequest req) {
        String servletPath = req.getServletPath();
        String pathInfo = req.getPathInfo();
        return (servletPath == null ? "" : servletPath) + (pathInfo == null ? "" : pathInfo);
    }

    private static String normalizePath(String rawPath) {
        if (rawPath == null) {
            return "";
        }
        String path = rawPath.trim().toLowerCase(Locale.ENGLISH);
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private static boolean isPublicPath(String path) {
        return path == null || path.isEmpty() || "/".equals(path)
                || "/index.html".equals(path) || "/index.jsp".equals(path)
                || "/listings".equals(path) || "/listings.html".equals(path) || "/listings.jsp".equals(path)
                || "/login.html".equals(path) || "/login.jsp".equals(path)
                || "/login".equals(path) || "/register".equals(path) || "/logout".equals(path)
                || "/session-status".equals(path)
                || path.startsWith("/assets/") || path.startsWith("/css/")
                || path.startsWith("/js/") || path.startsWith("/fonts/");
    }

    private static boolean isAdminPath(String p) {
        return p.startsWith("/admin");
    }

    private static boolean isSellerPath(String p) {
        return isSellerPage(p) || p.startsWith("/seller/") || isSellerAction(p);
    }

    private static boolean isBuyerPath(String p) {
        return isBuyerPage(p) || p.startsWith("/buyer/") || p.startsWith("/buy/") || isBuyerAction(p);
    }

    private static boolean isAccountPath(String p) {
        return isAccountPage(p) || p.startsWith("/account/");
    }

    private static boolean isSellerPage(String p) {
        return "/create-item".equals(p) || "/create-item.html".equals(p) || "/create-item.jsp".equals(p)
                || "/my-listings".equals(p) || "/my-listings.html".equals(p) || "/my-listings.jsp".equals(p);
    }

    private static boolean isBuyerPage(String p) {
        return "/cart".equals(p) || "/cart.html".equals(p) || "/cart.jsp".equals(p)
                || "/checkout".equals(p) || "/checkout.html".equals(p) || "/checkout.jsp".equals(p)
                || "/purchase".equals(p) || "/purchase.html".equals(p) || "/purchase.jsp".equals(p)
                || "/order-placed".equals(p) || "/order-placed.html".equals(p) || "/order-placed.jsp".equals(p);
    }

    private static boolean isAccountPage(String p) {
        return "/profile".equals(p) || "/profile.html".equals(p) || "/profile.jsp".equals(p)
                || "/chat".equals(p) || "/chat.html".equals(p) || "/chat.jsp".equals(p)
                || "/trading-posts".equals(p) || "/trading-posts.html".equals(p) || "/trading-posts.jsp".equals(p);
    }

    private static boolean isSellerAction(String p) {
        return "/create-item".equals(p) || "/add-item".equals(p)
                || "/update-item".equals(p) || "/delete-item".equals(p)
                || "/edit-item".equals(p) || "/create-listing".equals(p)
                || "/update-listing".equals(p) || "/delete-listing".equals(p);
    }

    private static boolean isBuyerAction(String p) {
        return "/add-to-cart".equals(p) || "/update-cart".equals(p)
                || "/remove-from-cart".equals(p) || "/place-order".equals(p)
                || "/checkout".equals(p) || "/add-to-collection".equals(p)
                || "/remove-from-collection".equals(p) || "/add-favourite".equals(p)
                || "/remove-favourite".equals(p) || "/orders".equals(p)
                || "/order-history".equals(p);
    }

    private void redirectToLogin(HttpServletRequest req, HttpServletResponse res, String combinedPath)
            throws IOException {
        HttpSession session = req.getSession(true);
        String target = "/index.html";
        if ("GET".equalsIgnoreCase(req.getMethod()) && combinedPath != null && combinedPath.startsWith("/")) {
            String qs = req.getQueryString();
            target = (qs == null || qs.isEmpty()) ? combinedPath : combinedPath + "?" + qs;
        }
        session.setAttribute("redirectAfterLogin", target);
        res.sendRedirect(req.getContextPath() + "/login.jsp?required=1");
    }

    @Override
    public void destroy() { }
}
