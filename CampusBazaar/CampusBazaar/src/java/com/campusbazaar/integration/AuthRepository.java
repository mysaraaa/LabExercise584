package com.campusbazaar.integration;

import java.sql.SQLException;

/**
 * Contract between Person 1 authentication and Person 2's UserDAO/DBConnection.
 * Person 2 should implement this interface in an adapter using the group's Derby schema.
 */
public interface AuthRepository {
    Account findByLogin(String usernameOrEmail) throws SQLException;
    boolean usernameExists(String username) throws SQLException;
    boolean emailExists(String email) throws SQLException;
    void createUser(NewUser user) throws SQLException;

    final class Account {
        public final String id;
        public final String username;
        public final String email;
        public final String passwordHash;
        public final String role;
        public final boolean admin;
        public final String status;

        public Account(String id, String username, String email,
                       String passwordHash, String role, boolean admin) {
            this(id, username, email, passwordHash, role, admin, "ACTIVE");
        }

        public Account(String id, String username, String email,
                       String passwordHash, String role, boolean admin,
                       String status) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.passwordHash = passwordHash;
            this.role = role;
            this.admin = admin;
            this.status = status == null || status.trim().isEmpty() ? "ACTIVE" : status.trim();
        }

        public boolean isActive() {
            return "ACTIVE".equalsIgnoreCase(status);
        }
    }

    final class NewUser {
        public final String username, email, address, phone, passwordHash, role;
        public NewUser(String username, String email, String address,
                       String phone, String passwordHash, String role) {
            this.username = username;
            this.email = email;
            this.address = address;
            this.phone = phone;
            this.passwordHash = passwordHash;
            this.role = role;
        }
    }
}
