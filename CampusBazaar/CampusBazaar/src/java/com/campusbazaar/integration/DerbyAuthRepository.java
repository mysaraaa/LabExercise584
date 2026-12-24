package com.campusbazaar.integration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Derby authentication adapter.
 * Configure a GlassFish JDBC resource named jdbc/CampusBazaarDB.
 */
public class DerbyAuthRepository implements AuthRepository {
    private DataSource dataSource;

    private Connection connection() throws SQLException {
        try {
            if (dataSource == null) {
                dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/CampusBazaarDB");
            }
            return dataSource.getConnection();
        } catch (NamingException ex) {
            throw new SQLException("JNDI resource java:comp/env/jdbc/CampusBazaarDB is not configured.", ex);
        }
    }

    @Override
    public Account findByLogin(String login) throws SQLException {
        String userSql = "SELECT userID, username, userEmail, password, userRole "
                + "FROM Users WHERE LOWER(username)=LOWER(?) OR LOWER(userEmail)=LOWER(?)";
        try (Connection c = connection();
             PreparedStatement ps = c.prepareStatement(userSql)) {
            ps.setString(1, login);
            ps.setString(2, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("userRole");
                    return new Account(String.valueOf(rs.getInt("userID")),
                            rs.getString("username"), rs.getString("userEmail"),
                            rs.getString("password"), role,
                            "ADMIN".equalsIgnoreCase(role));
                }
            }
        }

        String adminSql = "SELECT adminID, adminUsername, password FROM Admin "
                + "WHERE LOWER(adminUsername)=LOWER(?)";
        try (Connection c = connection();
             PreparedStatement ps = c.prepareStatement(adminSql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account("ADMIN-" + rs.getInt("adminID"),
                            rs.getString("adminUsername"), "",
                            rs.getString("password"), "ADMIN", true);
                }
            }
        }
        return null;
    }

    @Override
    public boolean usernameExists(String username) throws SQLException {
        return exists("SELECT 1 FROM Users WHERE LOWER(username)=LOWER(?)", username);
    }

    @Override
    public boolean emailExists(String email) throws SQLException {
        return exists("SELECT 1 FROM Users WHERE LOWER(userEmail)=LOWER(?)", email);
    }

    private boolean exists(String sql, String value) throws SQLException {
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void createUser(NewUser user) throws SQLException {
        String sql = "INSERT INTO Users "
                + "(username, userEmail, userAddress, userPhoneNum, password, accountStatus, userRole) "
                + "VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?)";
        try (Connection c = connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.username);
            ps.setString(2, user.email);
            ps.setString(3, user.address);
            ps.setString(4, user.phone);
            ps.setString(5, user.passwordHash);
            ps.setString(6, user.role);
            ps.executeUpdate();
        }
    }
}
