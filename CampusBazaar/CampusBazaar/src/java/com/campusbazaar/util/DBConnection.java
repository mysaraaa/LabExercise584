package com.campusbazaar.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class DBConnection {
    private static final String JNDI_NAME = "java:comp/env/jdbc/CampusBazaarDB";
    private static final String FALLBACK_URL = "jdbc:derby://localhost:1527/CampusBazaarDB";
    private static final String FALLBACK_USER = "app";
    private static final String FALLBACK_PASSWORD = "app";

    public static Connection createConnection() throws SQLException {
        // Prefer the GlassFish JNDI DataSource configured in web.xml.
        try {
            DataSource ds = (DataSource) new InitialContext().lookup(JNDI_NAME);
            return ds.getConnection();
        } catch (NamingException ex) {
            // Fall back to direct Derby ClientDriver connection (lab pattern).
            try {
                Class.forName("org.apache.derby.jdbc.ClientDriver");
            } catch (ClassNotFoundException cnf) {
                throw new SQLException("Apache Derby ClientDriver not found.", cnf);
            }
            return DriverManager.getConnection(FALLBACK_URL, FALLBACK_USER, FALLBACK_PASSWORD);
        }
    }
}
