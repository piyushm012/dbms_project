
package com.admission.admission;

import java.sql.Date;

public class Admission {

    private int admissionId;
    private int studentId;
    private int courseId;
    private Date admissionDate;
    private String paymentStatus;
    private String admissionStatus;

    // Default Constructor
    public Admission() {
    }

    // Parameterized Constructor
    public Admission(int studentId, int courseId,
                     Date admissionDate,
                     String paymentStatus,
                     String admissionStatus) {

        this.studentId = studentId;
        this.courseId = courseId;
        this.admissionDate = admissionDate;
        this.paymentStatus = paymentStatus;
        this.admissionStatus = admissionStatus;
    }

    // Getters and Setters

    public int getAdmissionId() {
        return admissionId;
    }

    public void setAdmissionId(int admissionId) {
        this.admissionId = admissionId;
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

    public Date getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(Date admissionDate) {
        this.admissionDate = admissionDate;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getAdmissionStatus() {
        return admissionStatus;
    }

    public void setAdmissionStatus(String admissionStatus) {
        this.admissionStatus = admissionStatus;
    }
}
