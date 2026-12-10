
package com.admission.inquiry;

import com.admission.util.DBConnection;
import com.admission.util.InputValidator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class InquiryDAO {

    private static final Logger LOGGER =
            Logger.getLogger(InquiryDAO.class.getName());

    // 1. Add Inquiry
    public boolean addInquiry(Inquiry inquiry) {

        if (inquiry == null
                || !InputValidator.isValidId(inquiry.getStudentId())
                || !InputValidator.isValidId(inquiry.getCourseId())
                || !InputValidator.isNotEmpty(inquiry.getMessage())
                || !InputValidator.isNotEmpty(inquiry.getStatus())) {

            LOGGER.warning("Invalid inquiry details for registration.");
            return false;
        }

        String sql = "INSERT INTO inquiries " +
                "(student_id, course_id, message, status) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, inquiry.getStudentId());
            ps.setInt(2, inquiry.getCourseId());
            ps.setString(3, inquiry.getMessage().trim());
            ps.setString(4, inquiry.getStatus().trim());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to add inquiry.", e);
            return false;
        }
    }

    // 2. Get All Inquiries
    public List<Inquiry> getAllInquiries() {

        List<Inquiry> inquiries = new ArrayList<>();

        String sql = "SELECT inquiry_id, student_id, course_id, " +
                "inquiry_date, message, status FROM inquiries";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Inquiry inquiry = new Inquiry();

                inquiry.setInquiryId(rs.getInt("inquiry_id"));
                inquiry.setStudentId(rs.getInt("student_id"));
                inquiry.setCourseId(rs.getInt("course_id"));
                inquiry.setInquiryDate(rs.getTimestamp("inquiry_date"));
                inquiry.setMessage(rs.getString("message"));
                inquiry.setStatus(rs.getString("status"));

                inquiries.add(inquiry);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve inquiries.", e);
        }

        return inquiries;
    }

    // 3. Get Inquiry By ID
    public Inquiry getInquiryById(int inquiryId) {

        if (!InputValidator.isValidId(inquiryId)) {
            LOGGER.warning("Invalid Inquiry ID for retrieval.");
            return null;
        }

        String sql = "SELECT inquiry_id, student_id, course_id, " +
                "inquiry_date, message, status " +
                "FROM inquiries WHERE inquiry_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, inquiryId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Inquiry inquiry = new Inquiry();

                    inquiry.setInquiryId(rs.getInt("inquiry_id"));
                    inquiry.setStudentId(rs.getInt("student_id"));
                    inquiry.setCourseId(rs.getInt("course_id"));
                    inquiry.setInquiryDate(rs.getTimestamp("inquiry_date"));
                    inquiry.setMessage(rs.getString("message"));
                    inquiry.setStatus(rs.getString("status"));

                    return inquiry;
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve inquiry by ID.", e);
        }

        return null;
    }

    // 4. Update Inquiry
    public boolean updateInquiry(Inquiry inquiry) {

        if (inquiry == null
                || !InputValidator.isValidId(inquiry.getInquiryId())
                || !InputValidator.isValidId(inquiry.getStudentId())
                || !InputValidator.isValidId(inquiry.getCourseId())
                || !InputValidator.isNotEmpty(inquiry.getMessage())
                || !InputValidator.isNotEmpty(inquiry.getStatus())) {

            LOGGER.warning("Invalid inquiry details for update.");
            return false;
        }

        String sql = "UPDATE inquiries SET student_id = ?, " +
                "course_id = ?, message = ?, status = ? " +
                "WHERE inquiry_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, inquiry.getStudentId());
            ps.setInt(2, inquiry.getCourseId());
            ps.setString(3, inquiry.getMessage().trim());
            ps.setString(4, inquiry.getStatus().trim());
            ps.setInt(5, inquiry.getInquiryId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update inquiry.", e);
            return false;
        }
    }

    // 5. Delete Inquiry
    public boolean deleteInquiry(int inquiryId) {

        if (!InputValidator.isValidId(inquiryId)) {
            LOGGER.warning("Invalid Inquiry ID for deletion.");
            return false;
        }

        String sql = "DELETE FROM inquiries WHERE inquiry_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, inquiryId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete inquiry.", e);
            return false;
        }
    }
}
