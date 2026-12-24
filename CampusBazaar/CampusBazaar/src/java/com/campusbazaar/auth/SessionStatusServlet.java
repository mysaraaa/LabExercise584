package com.campusbazaar.auth;

import java.io.IOException;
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
        boolean signedIn = session != null && session.getAttribute("userId") != null;
        boolean admin = signedIn && Boolean.TRUE.equals(session.getAttribute("isAdmin"));
        String role = signedIn && session.getAttribute("userRole") != null
                ? String.valueOf(session.getAttribute("userRole")) : "";

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.getWriter().write("{\"signedIn\":" + signedIn + ",\"admin\":" + admin
                + ",\"role\":\"" + role.replace("\\", "") + "\"}");
    }
}
