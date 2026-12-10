
package com.admission.student;

import java.util.List;
import java.util.Scanner;

public class StudentTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        StudentDAO studentDAO = new StudentDAO();

        while (true) {

            System.out.println("\n===== STUDENT MANAGEMENT =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Get Student By ID");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Student Login Test");
            System.out.println("7. Exit");

            System.out.print("Enter Your Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                // 1. Add Student
                case 1:

                    Student newStudent = new Student();

                    System.out.print("Enter Student Name: ");
                    newStudent.setStudentName(sc.nextLine());

                    System.out.print("Enter Email: ");
                    newStudent.setEmail(sc.nextLine());

                    System.out.print("Enter Mobile: ");
                    newStudent.setMobile(sc.nextLine());

                    System.out.print("Enter Password: ");
                    newStudent.setPassword(sc.nextLine());

                    System.out.print("Enter Gender: ");
                    newStudent.setGender(sc.nextLine());

                    System.out.print("Enter Qualification: ");
                    newStudent.setQualification(sc.nextLine());

                    System.out.print("Enter Address: ");
                    newStudent.setAddress(sc.nextLine());

                    newStudent.setAccountStatus("ACTIVE");

                    if (studentDAO.addStudent(newStudent)) {
                        System.out.println("Student Added Successfully!");
                    } else {
                        System.out.println("Student Addition Failed!");
                    }

                    break;

                // 2. View All Students
                case 2:

                    List<Student> students = studentDAO.getAllStudents();

                    if (students.isEmpty()) {
                        System.out.println("No Students Found!");
                    } else {

                        System.out.println("\n===== ALL STUDENTS =====");

                        for (Student student : students) {

                            System.out.println("\nStudent ID: " + student.getStudentId());
                            System.out.println("Name: " + student.getStudentName());
                            System.out.println("Email: " + student.getEmail());
                            System.out.println("Mobile: " + student.getMobile());
                            System.out.println("Gender: " + student.getGender());
                            System.out.println("Qualification: " + student.getQualification());
                            System.out.println("Address: " + student.getAddress());
                            System.out.println("Status: " + student.getAccountStatus());

                            System.out.println("-------------------------");
                        }
                    }

                    break;

                // 3. Get Student By ID
                case 3:

                    System.out.print("Enter Student ID: ");
                    int searchId = sc.nextInt();

                    Student foundStudent =
                            studentDAO.getStudentById(searchId);

                    if (foundStudent != null) {

                        System.out.println("\nStudent Found!");
                        System.out.println("ID: " + foundStudent.getStudentId());
                        System.out.println("Name: " + foundStudent.getStudentName());
                        System.out.println("Email: " + foundStudent.getEmail());
                        System.out.println("Mobile: " + foundStudent.getMobile());
                        System.out.println("Gender: " + foundStudent.getGender());
                        System.out.println("Qualification: " + foundStudent.getQualification());
                        System.out.println("Address: " + foundStudent.getAddress());
                        System.out.println("Status: " + foundStudent.getAccountStatus());

                    } else {
                        System.out.println("Student Not Found!");
                    }

                    break;

                // 4. Update Student
                case 4:

                    System.out.print("Enter Student ID to Update: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();

                    Student studentToUpdate =
                            studentDAO.getStudentById(updateId);

                    if (studentToUpdate == null) {
                        System.out.println("Student Not Found!");
                        break;
                    }

                    System.out.print("Enter New Student Name: ");
                    studentToUpdate.setStudentName(sc.nextLine());

                    System.out.print("Enter New Email: ");
                    studentToUpdate.setEmail(sc.nextLine());

                    System.out.print("Enter New Mobile: ");
                    studentToUpdate.setMobile(sc.nextLine());

                    System.out.print("Enter New Gender: ");
                    studentToUpdate.setGender(sc.nextLine());

                    System.out.print("Enter New Qualification: ");
                    studentToUpdate.setQualification(sc.nextLine());

                    System.out.print("Enter New Address: ");
                    studentToUpdate.setAddress(sc.nextLine());

                    if (studentDAO.updateStudent(studentToUpdate)) {
                        System.out.println("Student Updated Successfully!");
                    } else {
                        System.out.println("Student Update Failed!");
                    }

                    break;

                // 5. Delete Student
                case 5:

                    System.out.print("Enter Student ID to Delete: ");
                    int deleteId = sc.nextInt();

                    Student studentToDelete =
                            studentDAO.getStudentById(deleteId);

                    if (studentToDelete == null) {
                        System.out.println("Student Not Found!");
                    } else if (studentDAO.deleteStudent(deleteId)) {
                        System.out.println("Student Deleted Successfully!");
                    } else {
                        System.out.println("Student Deletion Failed!");
                        System.out.println(
                                "Student may be linked with an admission or inquiry."
                        );
                    }

                    break;

                // 6. Student Login Test
                case 6:

                    sc.nextLine();

                    System.out.print("Enter Student Email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();

                    boolean loginResult =
                            studentDAO.validateStudent(email, password);

                    if (loginResult) {
                        System.out.println("Student Login Successful!");
                    } else {
                        System.out.println("Invalid Email or Password!");
                    }

                    break;

                // 7. Exit
                case 7:

                    System.out.println("Student Test Finished!");
                    sc.close();
                    return;

                default:

                    System.out.println("Invalid Choice! Try Again.");
            }
        }
    }
}
