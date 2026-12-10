
package com.admission.student;

import com.admission.util.DBConnection;
import com.admission.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class StudentPasswordMigration {

    public static void main(String[] args) {

        String selectSQL =
                "SELECT student_id, password FROM students";

        String updateSQL =
                "UPDATE students SET password = ? WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                Map<Integer, String> passwords = new LinkedHashMap<>();

                // Read Existing Student Passwords
                try (PreparedStatement ps =
                             connection.prepareStatement(selectSQL);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        passwords.put(
                                rs.getInt("student_id"),
                                rs.getString("password")
                        );
                    }
                }

                int migratedCount = 0;

                // Convert Plain Text Passwords into BCrypt Hashes
                try (PreparedStatement ps =
                             connection.prepareStatement(updateSQL)) {

                    for (Map.Entry<Integer, String> entry
                            : passwords.entrySet()) {

                        String oldPassword = entry.getValue();

                        if (oldPassword == null) {
                            throw new SQLException(
                                    "Null password found for student ID: "
                                            + entry.getKey()
                            );
                        }

                        // Skip Already Hashed Passwords
                        if (oldPassword.startsWith("$2a$")
                                || oldPassword.startsWith("$2b$")
                                || oldPassword.startsWith("$2y$")) {

                            continue;
                        }

                        String hashedPassword =
                                PasswordUtil.hashPassword(oldPassword);

                        ps.setString(1, hashedPassword);
                        ps.setInt(2, entry.getKey());

                        ps.addBatch();

                        migratedCount++;
                    }

                    ps.executeBatch();
                }

                connection.commit();

                System.out.println(
                        "Student Password Migration Successful!"
                );

                System.out.println(
                        "Passwords Migrated: " + migratedCount
                );

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                        "Migration Failed! Changes Rolled Back."
                );

                e.printStackTrace();

            } finally {

                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
}
