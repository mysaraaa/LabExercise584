package com.campusbazaar.auth;

import com.campusbazaar.filter.AuthFilter;
import com.campusbazaar.integration.AuthRepository;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String login = trim(request.getParameter("login"));
        String password = request.getParameter("password");
        if (login.isEmpty() || password == null || password.isEmpty()) {
            fail(request, response, "Please enter your username/email and password.", login);
            return;
        }

        AuthRepository repository = AuthRepositoryProvider.get(getServletContext());
        if (repository == null) {
            fail(request, response, "Authentication database is not connected yet. Please contact the project team.", login);
            return;
        }

        try {
            AuthRepository.Account account = repository.findByLogin(login);
            boolean passwordValid = account != null
                    && account.passwordHash != null
                    && (account.passwordHash.startsWith("pbkdf2$")
                        ? PasswordUtil.verify(password, account.passwordHash)
                        : password.equals(account.passwordHash));
            if (!passwordValid) {
                fail(request, response, "Invalid username/email or password.", login);
                return;
            }

            if (!account.isActive()) {
                fail(request, response, "Your account is currently "
                        + account.status.toLowerCase(Locale.ENGLISH)
                        + ". Please contact an administrator.", login);
                return;
            }

            HttpSession old = request.getSession(false);
            Object guestCart = old == null ? null : old.getAttribute("guestCart");
            Object cart = old == null ? null : old.getAttribute("cart");
            Object cartItems = old == null ? null : old.getAttribute("cartItems");
            String redirectAfterLogin = old == null ? null
                    : (String) old.getAttribute("redirectAfterLogin");
            if (old != null) {
                old.invalidate();
            }

            HttpSession session = request.getSession(true);
            request.changeSessionId();
            if (RoleAccess.canBuyRole(account.role, account.admin)) {
                if (guestCart != null) {
                    session.setAttribute("guestCart", guestCart);
                }
                if (cart != null) {
                    session.setAttribute("cart", cart);
                }
                if (cartItems != null) {
                    session.setAttribute("cartItems", cartItems);
                }
            }
            session.setAttribute("userId", account.id);
            session.setAttribute("username", account.username);
            session.setAttribute("email", account.email);
            session.setAttribute("role", account.role);
            session.setAttribute("userRole", account.role);
            session.setAttribute("isAdmin", Boolean.valueOf(account.admin));
            session.setMaxInactiveInterval(30 * 60);

            if (account.admin) {
                response.sendRedirect(request.getContextPath() + "/admin.html");
            } else if (redirectAfterLogin != null
                    && AuthFilter.canRoleAccessPath(account.role, account.admin, redirectAfterLogin)) {
                response.sendRedirect(request.getContextPath() + redirectAfterLogin);
            } else {
                response.sendRedirect(request.getContextPath() + "/index.html");
            }
        } catch (SQLException ex) {
            throw new ServletException("Unable to access account data.", ex);
        } catch (GeneralSecurityException ex) {
            throw new ServletException("Unable to verify password.", ex);
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse res, String message, String login)
            throws ServletException, IOException {
        req.setAttribute("loginError", message);
        req.setAttribute("loginValue", login);
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
