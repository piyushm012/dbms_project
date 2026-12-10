
package com.admission.admin;

import com.admission.util.DBConnection;
import com.admission.util.InputValidator;
import com.admission.util.PasswordUtil;

import java.sql.*;
import java.util.Locale;

public class AdminDAO {

    public boolean addAdmin(Admin admin) {

        if (admin == null
                || !InputValidator.isNotEmpty(admin.getUsername())
                || admin.getUsername().trim().length() > 50
                || !InputValidator.isValidEmail(admin.getEmail())
                || !InputValidator.isValidPassword(admin.getPassword())) {
            return false;
        }

        String sql = """
                INSERT INTO admin (username, password, email)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, admin.getUsername().trim());
            ps.setString(2, PasswordUtil.hashPassword(admin.getPassword()));
            ps.setString(3, admin.getEmail().trim().toLowerCase(Locale.ROOT));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean validateAdmin(String username, String password) {

        if (!InputValidator.isNotEmpty(username)
                || password == null) {
            return false;
        }

        String sql =
                "SELECT password FROM admin WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    try {
                        return PasswordUtil.checkPassword(
                                password,
                                rs.getString("password")
                        );
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public Admin getAdminByUsername(String username) {

        if (!InputValidator.isNotEmpty(username)) {
            return null;
        }

        String sql =
                "SELECT admin_id, username, email FROM admin WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Admin admin = new Admin();

                    admin.setAdminId(rs.getInt("admin_id"));
                    admin.setUsername(rs.getString("username"));
                    admin.setEmail(rs.getString("email"));

                    return admin;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateAdmin(Admin admin) {

        if (admin == null
                || admin.getAdminId() <= 0
                || !InputValidator.isNotEmpty(admin.getUsername())
                || admin.getUsername().trim().length() > 50
                || !InputValidator.isValidEmail(admin.getEmail())) {
            return false;
        }

        String sql = """
                UPDATE admin
                SET username = ?, email = ?
                WHERE admin_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, admin.getUsername().trim());
            ps.setString(2, admin.getEmail().trim().toLowerCase(Locale.ROOT));
            ps.setInt(3, admin.getAdminId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAdminPassword(int adminId, String newPassword) {

        if (adminId <= 0
                || !InputValidator.isValidPassword(newPassword)) {
            return false;
        }

        String sql =
                "UPDATE admin SET password = ? WHERE admin_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hashPassword(newPassword));
            ps.setInt(2, adminId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAdmin(int adminId) {

        if (adminId <= 0) {
            return false;
        }

        String sql =
                "DELETE FROM admin WHERE admin_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, adminId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
