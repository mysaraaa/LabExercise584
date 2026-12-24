package com.campusbazaar.auth;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class RoleAccess {
    private RoleAccess() { }

    private static String role(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) return "";
        Object value = session.getAttribute("userRole");
        return value == null ? "" : String.valueOf(value).toUpperCase();
    }

    public static boolean isSignedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    public static boolean canBuy(HttpServletRequest request) {
        String role = role(request);
        return "BUYER".equals(role) || "BOTH".equals(role);
    }

    public static boolean canSell(HttpServletRequest request) {
        String role = role(request);
        return "SELLER".equals(role) || "BOTH".equals(role);
    }

    public static boolean canAccessAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }
}
