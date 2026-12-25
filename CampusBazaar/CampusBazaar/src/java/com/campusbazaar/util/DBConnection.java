package com.campusbazaar.util;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class DBConnection {
    private static final String JNDI_NAME = "java:comp/env/jdbc/CampusBazaarDB";

    public static Connection createConnection() throws SQLException {
        try {
            DataSource ds = (DataSource) new InitialContext().lookup(JNDI_NAME);
            return ds.getConnection();
        } catch (NamingException ex) {
            throw new SQLException("JDBC resource " + JNDI_NAME + " is not configured.", ex);
        }
    }
}
