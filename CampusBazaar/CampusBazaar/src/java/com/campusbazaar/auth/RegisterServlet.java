package com.campusbazaar.auth;

import com.campusbazaar.integration.AuthRepository;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name="RegisterServlet", urlPatterns={"/register"})
public class RegisterServlet extends HttpServlet {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = value(request, "username");
        String email = value(request, "email");
        String address = value(request, "address");
        String phone = value(request, "phone");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");
        String role = value(request, "userRole").toUpperCase(java.util.Locale.ENGLISH);
        if (!"BUYER".equals(role) && !"SELLER".equals(role) && !"BOTH".equals(role)) role = "BOTH";

        if (username.isEmpty() || email.isEmpty() || address.isEmpty()
                || phone.isEmpty() || blank(password) || blank(confirm)) {
            fail(request, response, "Please complete all required fields.", username, email, address, phone, role);
            return;
        }
        if (username.length() < 3 || username.length() > 40) {
            fail(request, response, "Username must contain 3 to 40 characters.", username, email, address, phone, role);
            return;
        }
        if (!EMAIL.matcher(email).matches()) {
            fail(request, response, "Please enter a valid email address.", username, email, address, phone, role);
            return;
        }
        if (!PasswordUtil.isStrong(password)) {
            fail(request, response, "Password must have at least 8 characters, uppercase, lowercase, a number and a special character.", username, email, address, phone, role);
            return;
        }
        if (!password.equals(confirm)) {
            fail(request, response, "Password confirmation does not match.", username, email, address, phone, role);
            return;
        }

        AuthRepository repository = AuthRepositoryProvider.get(getServletContext());
        if (repository == null) {
            fail(request, response, "Registration database is not connected yet. Please contact the project team.", username, email, address, phone, role);
            return;
        }

        try {
            if (repository.usernameExists(username)) {
                fail(request, response, "This username is already registered.", username, email, address, phone, role);
                return;
            }
            if (repository.emailExists(email)) {
                fail(request, response, "This email address is already registered.", username, email, address, phone, role);
                return;
            }
            String hash = PasswordUtil.hash(password);
            repository.createUser(new AuthRepository.NewUser(username, email, address, phone, hash, role));
            request.setAttribute("registerSuccess", "Your account has been created. You can log in now.");
            request.setAttribute("showRegister", Boolean.TRUE);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        } catch (SQLException | GeneralSecurityException ex) {
            throw new ServletException("Unable to create account.", ex);
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse res, String message,
                      String username, String email, String address, String phone, String role)
            throws ServletException, IOException {
        req.setAttribute("registerError", message);
        req.setAttribute("showRegister", Boolean.TRUE);
        req.setAttribute("usernameValue", username);
        req.setAttribute("emailValue", email);
        req.setAttribute("addressValue", address);
        req.setAttribute("phoneValue", phone);
        req.setAttribute("userRoleValue", role);
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }
    private String value(HttpServletRequest r, String n) {
        String v = r.getParameter(n); return v == null ? "" : v.trim();
    }
    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
