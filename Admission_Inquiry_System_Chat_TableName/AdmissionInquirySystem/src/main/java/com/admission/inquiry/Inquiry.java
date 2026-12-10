
package com.admission.inquiry;

import java.sql.Timestamp;

public class Inquiry {

    private int inquiryId;
    private int studentId;
    private int courseId;
    private Timestamp inquiryDate;
    private String message;
    private String status;

    // Default Constructor
    public Inquiry() {
    }

    // Parameterized Constructor
    public Inquiry(int studentId, int courseId,
                   Timestamp inquiryDate, String message,
                   String status) {

        this.studentId = studentId;
        this.courseId = courseId;
        this.inquiryDate = inquiryDate;
        this.message = message;
        this.status = status;
    }

    // Getters and Setters

    public int getInquiryId() {
        return inquiryId;
    }

    public void setInquiryId(int inquiryId) {
        this.inquiryId = inquiryId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public Timestamp getInquiryDate() {
        return inquiryDate;
    }

    public void setInquiryDate(Timestamp inquiryDate) {
        this.inquiryDate = inquiryDate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
