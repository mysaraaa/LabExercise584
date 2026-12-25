<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String esc(Object value) {
        if (value == null) return "";
        return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String loginError = (String) request.getAttribute("loginError");
    String registerError = (String) request.getAttribute("registerError");
    String registerSuccess = (String) request.getAttribute("registerSuccess");
    boolean showRegister = Boolean.TRUE.equals(request.getAttribute("showRegister"));
    String notice = null;
    if ("1".equals(request.getParameter("logout"))) notice = "You have been logged out successfully.";
    else if ("1".equals(request.getParameter("required"))) notice = "Please log in to continue.";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login | CampusBazaar</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/login.css">
</head>
<body>
<main class="page-shell">
    <header class="site-header bar">
        <a class="brand logo" href="<%=request.getContextPath()%>/index.html">
            <img src="<%=request.getContextPath()%>/assets/images/logo.png" alt="CampusBazaar" height="56">
        </a>
        <nav class="main-nav nav" aria-label="Main navigation">
            <a href="<%=request.getContextPath()%>/index.html">Dashboard</a>
            <a href="<%=request.getContextPath()%>/listings">Listings</a>
            <a href="<%=request.getContextPath()%>/trading-posts.html">Posts</a>
            <a href="<%=request.getContextPath()%>/create-item.html">Sell</a>
            <a href="<%=request.getContextPath()%>/profile.html">Profile</a>
            <a href="<%=request.getContextPath()%>/admin.html" style="display:none">Admin</a>
            <a href="<%=request.getContextPath()%>/login.jsp" class="on">Log in</a>
            <a class="cart-link ib" href="<%=request.getContextPath()%>/cart.html" aria-label="Cart" style="display:none">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"
                     stroke="currentColor" stroke-width="2" stroke-linecap="round"
                     stroke-linejoin="round" aria-hidden="true">
                    <path d="M3 4h2l2.4 11.2a1 1 0 0 0 1 .8h8.8a1 1 0 0 0 1-.8L20 8H6"></path>
                    <circle cx="9" cy="20" r="1.3"></circle>
                    <circle cx="18" cy="20" r="1.3"></circle>
                </svg>
                <span data-cb-cart-badge="" class="cart-badge" style="display:none">0</span>
            </a>
        </nav>
    </header>

    <% if(notice!=null){ %><div class="notice info"><%=esc(notice)%></div><% } %>
    <% if(loginError!=null){ %><div class="notice error"><%=esc(loginError)%></div><% } %>
    <% if(registerError!=null){ %><div class="notice error"><%=esc(registerError)%></div><% } %>
    <% if(registerSuccess!=null){ %><div class="notice success"><%=esc(registerSuccess)%></div><% } %>

    <section class="auth-card <%=showRegister?"is-register":""%>" id="authCard">
        <div class="form-panel login-panel">
            <div class="form-content">
                <h1>Welcome back</h1>
                <p class="muted">Users and admins sign in here. You will land on the right dashboard.</p>
                <form action="<%=request.getContextPath()%>/login" method="post" class="auth-form">
                    <label class="field">Email or username
                        <input type="text" name="login" placeholder="Enter email or username" value="<%=esc(request.getAttribute("loginValue"))%>" autocomplete="username" required>
                    </label>
                    <label class="field">Password
                        <span class="password-wrap">
                            <input type="password" name="password" id="loginPassword" placeholder="Enter password" autocomplete="current-password" required>
                            <button type="button" class="password-toggle" data-target="loginPassword">Show</button>
                        </span>
                    </label>
                    <button type="submit" class="primary-btn">Log in</button>
                </form>
                <p class="mobile-switch">Don't have an account? <button type="button" data-show="register">Register</button></p>
            </div>
        </div>

        <div class="form-panel register-panel">
            <div class="form-content">
                <h1>Create account</h1>
                <p class="muted">Join CampusBazaar and give pre-loved items a new home.</p>
                <form action="<%=request.getContextPath()%>/register" method="post" class="auth-form" id="registerForm">
                    <label class="field">Username
                        <input type="text" name="username" placeholder="Choose a username" minlength="3" maxlength="40" value="<%=esc(request.getAttribute("usernameValue"))%>" autocomplete="username" required>
                    </label>
                    <label class="field">Email
                        <input type="email" name="email" placeholder="name@example.com" value="<%=esc(request.getAttribute("emailValue"))%>" autocomplete="email" required>
                    </label>
                    <div class="field-row">
                        <label class="field">Phone number
                            <input type="tel" name="phone" placeholder="Phone number" value="<%=esc(request.getAttribute("phoneValue"))%>" required>
                        </label>
                        <label class="field">Address
                            <input type="text" name="address" placeholder="Address" value="<%=esc(request.getAttribute("addressValue"))%>" required>
                        </label>
                    </div>
                    <label class="field">Account role
                        <select name="userRole" class="role-select" required>
                            <option value="BOTH" <%= "BUYER".equals(request.getAttribute("userRoleValue")) || "SELLER".equals(request.getAttribute("userRoleValue")) ? "" : "selected" %>>Buyer &amp; Seller</option>
                            <option value="BUYER" <%= "BUYER".equals(request.getAttribute("userRoleValue")) ? "selected" : "" %>>Buyer only</option>
                            <option value="SELLER" <%= "SELLER".equals(request.getAttribute("userRoleValue")) ? "selected" : "" %>>Seller only</option>
                        </select>
                    </label>
                    <label class="field">Password
                        <span class="password-wrap">
                            <input type="password" name="password" id="registerPassword" placeholder="Create password" autocomplete="new-password" required>
                            <button type="button" class="password-toggle" data-target="registerPassword">Show</button>
                        </span>
                    </label>
                    <ul class="requirements" id="requirements" aria-live="polite">
                        <li data-rule="length">At least 8 characters</li>
                        <li data-rule="upper">One uppercase letter</li>
                        <li data-rule="lower">One lowercase letter</li>
                        <li data-rule="number">One number</li>
                        <li data-rule="special">One special character</li>
                    </ul>
                    <label class="field">Confirm password
                        <span class="password-wrap">
                            <input type="password" name="confirmPassword" id="confirmPassword" placeholder="Confirm password" autocomplete="new-password" required>
                            <button type="button" class="password-toggle" data-target="confirmPassword">Show</button>
                        </span>
                    </label>
                    <p class="match-message" id="matchMessage" aria-live="polite"></p>
                    <button type="submit" class="primary-btn">Create account</button>
                </form>
                <p class="mobile-switch">Already registered? <button type="button" data-show="login">Login</button></p>
            </div>
        </div>

        <div class="overlay-track" aria-hidden="true">
            <div class="overlay-copy overlay-left">
                <span class="eyebrow">CAMPUS COMMUNITY</span>
                <h2>Good to see you again.</h2>
                <p>Log in and discover what your campus community has to offer.</p>
                <button type="button" class="outline-btn" data-show="register">Sign up</button>
            </div>
            <div class="overlay-copy overlay-right">
                <span class="eyebrow">A BETTER WAY TO REUSE</span>
                <h2>Make room for good finds.</h2>
                <p>Join CampusBazaar and give pre-loved items a new home.</p>
                <button type="button" class="outline-btn" data-show="login">Log in</button>
            </div>
        </div>
    </section>
</main>

<script src="<%=request.getContextPath()%>/js/login.js" defer></script>
<script src="<%=request.getContextPath()%>/js/navigation.js" defer></script>
</body>
</html>
