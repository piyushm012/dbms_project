
package com.admission.admission;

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

public class AdmissionDAO {

    private static final Logger LOGGER =
            Logger.getLogger(AdmissionDAO.class.getName());

    // 1. Add Admission
    public boolean addAdmission(Admission admission) {

        if (admission == null
                || admission.getStudentId() <= 0
                || admission.getCourseId() <= 0
                || admission.getAdmissionDate() == null
                || !InputValidator.isNotEmpty(admission.getPaymentStatus())
                || !InputValidator.isNotEmpty(admission.getAdmissionStatus())) {

            LOGGER.warning("Invalid admission details for registration.");
            return false;
        }

        String sql = "INSERT INTO admissions "
                + "(student_id, course_id, admission_date, payment_status, admission_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, admission.getStudentId());
            ps.setInt(2, admission.getCourseId());
            ps.setDate(3, admission.getAdmissionDate());
            ps.setString(4, admission.getPaymentStatus().trim());
            ps.setString(5, admission.getAdmissionStatus().trim());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to add admission.", e);
            return false;
        }
    }

    // 2. View All Admissions
    public List<Admission> getAllAdmissions() {

        List<Admission> admissions = new ArrayList<>();

        String sql = "SELECT admission_id, student_id, course_id, "
                + "admission_date, payment_status, admission_status "
                + "FROM admissions";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Admission admission = new Admission();

                admission.setAdmissionId(rs.getInt("admission_id"));
                admission.setStudentId(rs.getInt("student_id"));
                admission.setCourseId(rs.getInt("course_id"));
                admission.setAdmissionDate(rs.getDate("admission_date"));
                admission.setPaymentStatus(rs.getString("payment_status"));
                admission.setAdmissionStatus(rs.getString("admission_status"));

                admissions.add(admission);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve admissions.", e);
        }

        return admissions;
    }

    // 3. Get Admission By ID
    public Admission getAdmissionById(int admissionId) {

        if (admissionId <= 0) {
            LOGGER.warning("Invalid Admission ID for retrieval.");
            return null;
        }

        String sql = "SELECT admission_id, student_id, course_id, "
                + "admission_date, payment_status, admission_status "
                + "FROM admissions WHERE admission_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, admissionId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Admission admission = new Admission();

                    admission.setAdmissionId(rs.getInt("admission_id"));
                    admission.setStudentId(rs.getInt("student_id"));
                    admission.setCourseId(rs.getInt("course_id"));
                    admission.setAdmissionDate(rs.getDate("admission_date"));
                    admission.setPaymentStatus(rs.getString("payment_status"));
                    admission.setAdmissionStatus(rs.getString("admission_status"));

                    return admission;
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve admission by ID.", e);
        }

        return null;
    }

    // 4. Update Admission
    public boolean updateAdmission(Admission admission) {

        if (admission == null
                || admission.getAdmissionId() <= 0
                || admission.getStudentId() <= 0
                || admission.getCourseId() <= 0
                || admission.getAdmissionDate() == null
                || !InputValidator.isNotEmpty(admission.getPaymentStatus())
                || !InputValidator.isNotEmpty(admission.getAdmissionStatus())) {

            LOGGER.warning("Invalid admission details for update.");
            return false;
        }

        String sql = "UPDATE admissions SET "
                + "student_id = ?, course_id = ?, admission_date = ?, "
                + "payment_status = ?, admission_status = ? "
                + "WHERE admission_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, admission.getStudentId());
            ps.setInt(2, admission.getCourseId());
            ps.setDate(3, admission.getAdmissionDate());
            ps.setString(4, admission.getPaymentStatus().trim());
            ps.setString(5, admission.getAdmissionStatus().trim());
            ps.setInt(6, admission.getAdmissionId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update admission.", e);
            return false;
        }
    }

    // 5. Delete Admission
    public boolean deleteAdmission(int admissionId) {

        if (admissionId <= 0) {
            LOGGER.warning("Invalid Admission ID for deletion.");
            return false;
        }

        String sql = "DELETE FROM admissions WHERE admission_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, admissionId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete admission.", e);
            return false;
        }
    }
}
