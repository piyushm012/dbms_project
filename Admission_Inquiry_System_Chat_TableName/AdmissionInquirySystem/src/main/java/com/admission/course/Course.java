
package com.admission.course;

public class Course {

    private int courseId;
    private String courseName;
    private String courseDescription;
    private double courseFees;
    private String duration;
    private String courseStatus;

    // Default Constructor
    public Course() {
    }

    // Parameterized Constructor
    public Course(int courseId, String courseName,
                  String courseDescription, double courseFees,
                  String duration, String courseStatus) {

        this.courseId = courseId;
        this.courseName = courseName;
        this.courseDescription = courseDescription;
        this.courseFees = courseFees;
        this.duration = duration;
        this.courseStatus = courseStatus;
    }

    // Getters and Setters

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }

    public double getCourseFees() {
        return courseFees;
    }

    public void setCourseFees(double courseFees) {
        this.courseFees = courseFees;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getCourseStatus() {
        return courseStatus;
    }

    public void setCourseStatus(String courseStatus) {
        this.courseStatus = courseStatus;
    }
}
