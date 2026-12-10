
package com.admission.course;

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

public class CourseDAO {

    private static final Logger LOGGER =
            Logger.getLogger(CourseDAO.class.getName());

    // 1. Add Course
    public boolean addCourse(Course course) {

        if (course == null
                || !InputValidator.isNotEmpty(course.getCourseName())
                || course.getCourseName().trim().length() > 100
                || !InputValidator.isNotEmpty(course.getDuration())
                || course.getDuration().trim().length() > 50
                || !InputValidator.isValidFees(course.getCourseFees())
                || !InputValidator.isNotEmpty(course.getCourseStatus())) {

            LOGGER.warning("Invalid course details for registration.");
            return false;
        }

        String sql = "INSERT INTO courses "
                + "(course_name, duration, fees, description, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course.getCourseName().trim());
            ps.setString(2, course.getDuration().trim());
            ps.setDouble(3, course.getCourseFees());
            ps.setString(4, course.getCourseDescription());
            ps.setString(5, course.getCourseStatus().trim());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to add course.", e);
            return false;
        }
    }

    // 2. View All Courses
    public List<Course> getAllCourses() {

        List<Course> courses = new ArrayList<>();

        String sql = "SELECT course_id, course_name, duration, fees, "
                + "description, status FROM courses";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Course course = new Course();

                course.setCourseId(rs.getInt("course_id"));
                course.setCourseName(rs.getString("course_name"));
                course.setDuration(rs.getString("duration"));
                course.setCourseFees(rs.getDouble("fees"));
                course.setCourseDescription(rs.getString("description"));
                course.setCourseStatus(rs.getString("status"));

                courses.add(course);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve courses.", e);
        }

        return courses;
    }

    // 3. Get Course By ID
    public Course getCourseById(int courseId) {

        if (courseId <= 0) {
            LOGGER.warning("Invalid Course ID for retrieval.");
            return null;
        }

        String sql = "SELECT course_id, course_name, duration, fees, "
                + "description, status FROM courses WHERE course_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Course course = new Course();

                    course.setCourseId(rs.getInt("course_id"));
                    course.setCourseName(rs.getString("course_name"));
                    course.setDuration(rs.getString("duration"));
                    course.setCourseFees(rs.getDouble("fees"));
                    course.setCourseDescription(rs.getString("description"));
                    course.setCourseStatus(rs.getString("status"));

                    return course;
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve course by ID.", e);
        }

        return null;
    }

    // 4. Update Course
    public boolean updateCourse(Course course) {

        if (course == null
                || course.getCourseId() <= 0
                || !InputValidator.isNotEmpty(course.getCourseName())
                || course.getCourseName().trim().length() > 100
                || !InputValidator.isNotEmpty(course.getDuration())
                || course.getDuration().trim().length() > 50
                || !InputValidator.isValidFees(course.getCourseFees())
                || !InputValidator.isNotEmpty(course.getCourseStatus())) {

            LOGGER.warning("Invalid course details for update.");
            return false;
        }

        String sql = "UPDATE courses SET course_name = ?, "
                + "duration = ?, fees = ?, description = ?, status = ? "
                + "WHERE course_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course.getCourseName().trim());
            ps.setString(2, course.getDuration().trim());
            ps.setDouble(3, course.getCourseFees());
            ps.setString(4, course.getCourseDescription());
            ps.setString(5, course.getCourseStatus().trim());
            ps.setInt(6, course.getCourseId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update course.", e);
            return false;
        }
    }

    // 5. Delete Course
    public boolean deleteCourse(int courseId) {

        if (courseId <= 0) {
            LOGGER.warning("Invalid Course ID for deletion.");
            return false;
        }

        String sql = "DELETE FROM courses WHERE course_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete course.", e);
            return false;
        }
    }
}
