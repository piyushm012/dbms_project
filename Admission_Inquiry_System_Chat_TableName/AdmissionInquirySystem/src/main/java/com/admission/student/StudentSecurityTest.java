
package com.admission.student;

import com.admission.util.DBConnection;
import com.admission.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StudentSecurityTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        StudentDAO studentDAO = new StudentDAO();

        System.out.println("===== STUDENT SECURITY TEST =====");

        System.out.print("Enter Student Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Student Password: ");
        String password = sc.nextLine();

        // Test 1: Correct Password Login
        boolean correctLogin =
                studentDAO.validateStudent(email, password);

        System.out.println(
                "Correct Password Login: " + correctLogin
        );

        // Test 2: Wrong Password Login
        boolean wrongLogin =
                studentDAO.validateStudent(email, "wrong123");

        System.out.println(
                "Wrong Password Rejected: " + !wrongLogin
        );

        // Test 3: BCrypt Hash Verification
        String sql =
                "SELECT password FROM students WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword =
                            rs.getString("password");

                    boolean isBCryptHash =
                            storedPassword != null
                                    && (storedPassword.startsWith("$2a$")
                                    || storedPassword.startsWith("$2b$")
                                    || storedPassword.startsWith("$2y$"));

                    System.out.println(
                            "BCrypt Hash Stored: " + isBCryptHash
                    );

                    if (isBCryptHash) {

                        boolean hashCheck =
                                PasswordUtil.checkPassword(
                                        password,
                                        storedPassword
                                );

                        System.out.println(
                                "BCrypt Verification: " + hashCheck
                        );

                    }

                } else {
                    System.out.println("Student Record Not Found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Test Failed!");
            e.printStackTrace();
        }

        System.out.println("===== TEST COMPLETED =====");

        sc.close();
    }
}
