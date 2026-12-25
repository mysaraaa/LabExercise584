package com.campusbazaar.auth;

import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class RoleAccess {
    private RoleAccess() { }

    public static String getRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            return "";
        }
        Object value = session.getAttribute("userRole");
        return value == null ? "" : String.valueOf(value).trim().toUpperCase(Locale.ENGLISH);
    }

    public static Integer getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            return null;
        }
        Object value = session.getAttribute("userId");
        if (value instanceof Integer) {
            return (Integer) value;
        }
        try {
            return Integer.valueOf(String.valueOf(value).trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static boolean isSignedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    public static boolean canAccessAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return isSignedIn(request) && Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }

    public static boolean canBuy(HttpServletRequest request) {
        if (!isSignedIn(request) || canAccessAdmin(request)) {
            return false;
        }
        String role = getRole(request);
        return "BUYER".equals(role) || "BOTH".equals(role);
    }

    public static boolean canSell(HttpServletRequest request) {
        if (!isSignedIn(request) || canAccessAdmin(request)) {
            return false;
        }
        String role = getRole(request);
        return "SELLER".equals(role) || "BOTH".equals(role);
    }

    public static boolean canBuyRole(String role, boolean admin) {
        if (admin) {
            return false;
        }
        String normalized = role == null ? "" : role.trim().toUpperCase(Locale.ENGLISH);
        return "BUYER".equals(normalized) || "BOTH".equals(normalized);
    }

    public static boolean canSellRole(String role, boolean admin) {
        if (admin) {
            return false;
        }
        String normalized = role == null ? "" : role.trim().toUpperCase(Locale.ENGLISH);
        return "SELLER".equals(normalized) || "BOTH".equals(normalized);
    }
}
