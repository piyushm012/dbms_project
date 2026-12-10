package com.admission.student;

import java.sql.Timestamp;

public class Student {

    private int studentId;
    private String studentName;
    private String email;
    private String mobile;
    private String password;
    private String gender;
    private String qualification;
    private String address;
    private String accountStatus;
    private Timestamp createdAt;

    // Default Constructor
    public Student() {
    }

    // Parameterized Constructor
    public Student(int studentId, String studentName, String email,
                   String mobile, String password, String gender,
                   String qualification, String address,
                   String accountStatus, Timestamp createdAt) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
        this.gender = gender;
        this.qualification = qualification;
        this.address = address;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
