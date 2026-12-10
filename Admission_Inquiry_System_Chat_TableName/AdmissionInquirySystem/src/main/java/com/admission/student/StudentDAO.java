
package com.admission.student;

import com.admission.util.DBConnection;
import com.admission.util.InputValidator;
import com.admission.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentDAO {

    public boolean addStudent(Student student) {

        if (student == null
                || !InputValidator.isValidName(student.getStudentName())
                || !InputValidator.isValidEmail(student.getEmail())
                || !InputValidator.isValidMobile(student.getMobile())
                || !InputValidator.isValidPassword(student.getPassword())) {
            return false;
        }

        String sql = """
                INSERT INTO students
                (student_name, email, mobile, password, gender,
                 qualification, address, account_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getStudentName().trim());
            ps.setString(2, student.getEmail().trim().toLowerCase(Locale.ROOT));
            ps.setString(3, student.getMobile().trim());
            ps.setString(4, PasswordUtil.hashPassword(student.getPassword()));

            String gender = student.getGender();

            if (gender != null && !gender.isBlank()) {
                ps.setString(5, gender.trim().toLowerCase(Locale.ROOT));
            } else {
                ps.setNull(5, Types.VARCHAR);
            }

            ps.setString(6, student.getQualification());
            ps.setString(7, student.getAddress());

            // Student registration ke baad turant login kar sakta hai.
            ps.setString(8, "Active");

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean validateStudent(String email, String password) {

        if (!InputValidator.isValidEmail(email)
                || password == null) {
            return false;
        }

        String sql =
                "SELECT password FROM students WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String hashedPassword = rs.getString("password");

                    try {
                        return PasswordUtil.checkPassword(
                                password,
                                hashedPassword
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

    public Student getStudentByEmail(String email) {

        if (!InputValidator.isValidEmail(email)) {
            return null;
        }

        String sql =
                "SELECT * FROM students WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapStudent(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Student> getAllStudents() {

        List<Student> students = new ArrayList<>();

        String sql =
                "SELECT * FROM students ORDER BY student_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapStudent(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return students;
    }

    public Student getStudentById(int studentId) {

        if (studentId <= 0) {
            return null;
        }

        String sql =
                "SELECT * FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapStudent(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateStudent(Student student) {

        if (student == null || student.getStudentId() <= 0
                || !InputValidator.isValidName(student.getStudentName())
                || !InputValidator.isValidEmail(student.getEmail())
                || !InputValidator.isValidMobile(student.getMobile())) {
            return false;
        }

        String sql = """
                UPDATE students
                SET student_name = ?, email = ?, mobile = ?,
                    gender = ?, qualification = ?, address = ?,
                    account_status = ?
                WHERE student_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getStudentName().trim());
            ps.setString(2, student.getEmail().trim().toLowerCase(Locale.ROOT));
            ps.setString(3, student.getMobile().trim());

            String gender = student.getGender();

            if (gender != null && !gender.isBlank()) {
                ps.setString(4, gender.trim().toLowerCase(Locale.ROOT));
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            ps.setString(5, student.getQualification());
            ps.setString(6, student.getAddress());
            ps.setString(7, student.getAccountStatus());
            ps.setInt(8, student.getStudentId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudent(int studentId) {

        if (studentId <= 0) {
            return false;
        }

        String sql =
                "DELETE FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Student mapStudent(ResultSet rs) throws SQLException {

        Student student = new Student();

        student.setStudentId(rs.getInt("student_id"));
        student.setStudentName(rs.getString("student_name"));
        student.setEmail(rs.getString("email"));
        student.setMobile(rs.getString("mobile"));
        student.setGender(rs.getString("gender"));
        student.setQualification(rs.getString("qualification"));
        student.setAddress(rs.getString("address"));
        student.setAccountStatus(rs.getString("account_status"));
        student.setCreatedAt(rs.getTimestamp("created_at"));

        return student;
    }
}
