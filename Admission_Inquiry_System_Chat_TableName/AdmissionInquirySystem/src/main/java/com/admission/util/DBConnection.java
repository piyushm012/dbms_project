
package com.admission.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {

    private static final Logger LOGGER =
            Logger.getLogger(DBConnection.class.getName());

    // Override these with environment variables on each computer.
    private static final String URL = System.getenv().getOrDefault(
            "ADMISSION_DB_URL", "jdbc:mysql://localhost:3306/admission_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("ADMISSION_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("ADMISSION_DB_PASSWORD", "Piyush@1234");

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {

        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Database connection failed.", e);
            throw e;
        }
    }
}
