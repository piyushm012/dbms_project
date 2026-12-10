
package com.admission.util;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection()) {

            if (connection != null && !connection.isClosed()) {
                System.out.println("Database Connected Successfully!");
                System.out.println("Database: "
                        + connection.getCatalog());
            }

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            System.out.println("Error: " + e.getMessage());
        }
    }
}
