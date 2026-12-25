package com.campusbazaar.auth;

import java.io.IOException;
import java.util.Map;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "SessionStatusServlet", urlPatterns = {"/session-status"})
public class SessionStatusServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        boolean signedIn = RoleAccess.isSignedIn(request);
        boolean admin = RoleAccess.canAccessAdmin(request);
        String role = signedIn && session.getAttribute("userRole") != null
                ? String.valueOf(session.getAttribute("userRole")) : "";
        String username = signedIn && session.getAttribute("username") != null
                ? String.valueOf(session.getAttribute("username")) : "";
        int cartCount = 0;
        if (RoleAccess.canBuy(request)) {
            Object cartObj = session.getAttribute("cart");
            if (cartObj instanceof Map<?, ?>) {
                for (Object qtyObj : ((Map<?, ?>) cartObj).values()) {
                    if (qtyObj instanceof Number) {
                        int qty = ((Number) qtyObj).intValue();
                        if (qty > 0) {
                            cartCount += qty;
                        }
                    }
                }
            }
        }

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.getWriter().write("{\"signedIn\":" + signedIn
                + ",\"admin\":" + admin
                + ",\"role\":\"" + jsonEscape(role) + "\""
                + ",\"username\":\"" + jsonEscape(username) + "\""
                + ",\"cartCount\":" + cartCount + "}");
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "")
                .replace("\t", " ");
    }
}
