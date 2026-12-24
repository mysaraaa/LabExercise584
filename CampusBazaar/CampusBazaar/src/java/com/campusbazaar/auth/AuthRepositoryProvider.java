package com.campusbazaar.auth;

import com.campusbazaar.integration.AuthRepository;
import javax.servlet.ServletContext;

public final class AuthRepositoryProvider {
    private AuthRepositoryProvider() { }

    public static AuthRepository get(ServletContext context) {
        String className = context.getInitParameter("authRepositoryClass");
        if (className == null || className.trim().isEmpty()) return null;
        try {
            Class<?> type = Class.forName(className.trim());
            Object instance = type.newInstance();
            if (!(instance instanceof AuthRepository)) {
                throw new IllegalStateException(className + " must implement AuthRepository");
            }
            return (AuthRepository) instance;
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot initialise authentication repository: "
                    + className, ex);
        }
    }
}
