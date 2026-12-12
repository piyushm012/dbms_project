
package com.admission.admin;

import com.admission.util.PasswordUtil;
import com.admission.util.DBConnection;

import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class AdminTest {

    public static void main(String[] args) {

        AdminDAO adminDAO = new AdminDAO();

        String username = "Admin123";
        String password = "Admin@123";

        System.out.println("===== Admin Testing Started =====");

        Console console = System.console();

        if (console != null) {
            char[] chars = console.readPassword("Enter Admin Password: ");
            password = new String(chars);
        } else {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter Admin Password: ");
            password = scanner.nextLine();
        }

        // Admin Login Test
        boolean loginResult =
                adminDAO.validateAdmin(username, password);

        System.out.println("Admin Login: " + loginResult);

        // Wrong Password Test
        boolean wrongLogin =
                adminDAO.validateAdmin(username, "WrongPassword123");

        System.out.println("Wrong Password Rejected: " + !wrongLogin);

        // BCrypt Test
        String sql =
                "SELECT password FROM admin WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("password");

                    boolean isBCryptHash =
                            storedPassword != null &&
                                    (storedPassword.startsWith("$2a$") ||
                                            storedPassword.startsWith("$2b$") ||
                                            storedPassword.startsWith("$2y$"));

                    System.out.println("BCrypt Hash Stored: " + isBCryptHash);

                    boolean hashCheck = false;

                    if (isBCryptHash) {
                        hashCheck = PasswordUtil.checkPassword(
                                password, storedPassword
                        );
                    }

                    System.out.println("BCrypt Verification: " + hashCheck);

                } else {
                    System.out.println("Admin Record Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Database Test Failed!");
            e.printStackTrace();
        }

        System.out.println("===== Admin Testing Completed =====");
    }
}
