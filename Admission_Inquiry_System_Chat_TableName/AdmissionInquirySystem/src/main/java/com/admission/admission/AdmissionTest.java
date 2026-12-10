
package com.admission.admission;

import com.admission.student.Student;
import com.admission.student.StudentDAO;
import com.admission.course.Course;
import com.admission.course.CourseDAO;

import java.sql.Date;
import java.util.List;
import java.util.Scanner;

public class AdmissionTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        AdmissionDAO admissionDAO = new AdmissionDAO();
        StudentDAO studentDAO = new StudentDAO();
        CourseDAO courseDAO = new CourseDAO();

        while (true) {

            System.out.println("\n===== ADMISSION MANAGEMENT =====");
            System.out.println("1. Add Admission");
            System.out.println("2. View All Admissions");
            System.out.println("3. Get Admission By ID");
            System.out.println("4. Update Admission");
            System.out.println("5. Delete Admission");
            System.out.println("6. Exit");

            System.out.print("Enter Your Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                // 1. Add Admission
                case 1:

                    // Display Students
                    List<Student> students = studentDAO.getAllStudents();

                    if (students.isEmpty()) {
                        System.out.println("No Students Found! Please Register a Student First.");
                        break;
                    }

                    System.out.println("\n===== AVAILABLE STUDENTS =====");

                    for (Student s : students) {
                        System.out.println(
                                "ID: " + s.getStudentId()
                                        + " | Name: " + s.getStudentName()
                        );
                    }

                    System.out.print("Select Student ID: ");
                    int studentId = sc.nextInt();

                    boolean studentExists = students.stream()
                            .anyMatch(s -> s.getStudentId() == studentId);

                    if (!studentExists) {
                        System.out.println("Invalid Student ID!");
                        break;
                    }

                    // Display Courses
                    List<Course> courses = courseDAO.getAllCourses();

                    if (courses.isEmpty()) {
                        System.out.println("No Courses Found!");
                        break;
                    }

                    System.out.println("\n===== AVAILABLE COURSES =====");

                    for (Course c : courses) {
                        System.out.println(
                                "ID: " + c.getCourseId()
                                        + " | Name: " + c.getCourseName()
                        );
                    }

                    System.out.print("Select Course ID: ");
                    int courseId = sc.nextInt();
                    sc.nextLine();

                    boolean courseExists = courses.stream()
                            .anyMatch(c -> c.getCourseId() == courseId);

                    if (!courseExists) {
                        System.out.println("Invalid Course ID!");
                        break;
                    }

                    System.out.print("Enter Admission Date (yyyy-mm-dd): ");
                    String dateInput = sc.nextLine();

                    System.out.print("Enter Payment Status (Pending/Paid): ");
                    String paymentStatus = sc.nextLine();

                    System.out.print("Enter Admission Status (Confirmed/Pending): ");
                    String admissionStatus = sc.nextLine();

                    try {

                        Admission admission = new Admission(
                                studentId,
                                courseId,
                                Date.valueOf(dateInput),
                                paymentStatus,
                                admissionStatus
                        );

                        if (admissionDAO.addAdmission(admission)) {
                            System.out.println("Admission Added Successfully!");
                        } else {
                            System.out.println("Admission Addition Failed!");
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid Date! Use yyyy-mm-dd format.");
                    }

                    break;

                // 2. View All Admissions
                case 2:

                    List<Admission> admissions =
                            admissionDAO.getAllAdmissions();

                    if (admissions.isEmpty()) {
                        System.out.println("No Admissions Found!");
                    } else {

                        for (Admission a : admissions) {

                            System.out.println("\nAdmission ID: " + a.getAdmissionId());
                            System.out.println("Student ID: " + a.getStudentId());
                            System.out.println("Course ID: " + a.getCourseId());
                            System.out.println("Admission Date: " + a.getAdmissionDate());
                            System.out.println("Payment Status: " + a.getPaymentStatus());
                            System.out.println("Admission Status: " + a.getAdmissionStatus());
                        }
                    }

                    break;

                // 3. Get Admission By ID
                case 3:

                    System.out.print("Enter Admission ID: ");
                    int searchId = sc.nextInt();

                    Admission foundAdmission =
                            admissionDAO.getAdmissionById(searchId);

                    if (foundAdmission != null) {

                        System.out.println("\nAdmission ID: " + foundAdmission.getAdmissionId());
                        System.out.println("Student ID: " + foundAdmission.getStudentId());
                        System.out.println("Course ID: " + foundAdmission.getCourseId());
                        System.out.println("Admission Date: " + foundAdmission.getAdmissionDate());
                        System.out.println("Payment Status: " + foundAdmission.getPaymentStatus());
                        System.out.println("Admission Status: " + foundAdmission.getAdmissionStatus());

                    } else {
                        System.out.println("Admission Not Found!");
                    }

                    break;

                // 4. Update Admission
                case 4:

                    System.out.print("Enter Admission ID to Update: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();

                    Admission existingAdmission =
                            admissionDAO.getAdmissionById(updateId);

                    if (existingAdmission == null) {
                        System.out.println("Admission Not Found!");
                        break;
                    }

                    System.out.print("Enter New Admission Date (yyyy-mm-dd): ");
                    String newDate = sc.nextLine();

                    System.out.print("Enter New Payment Status: ");
                    String newPaymentStatus = sc.nextLine();

                    System.out.print("Enter New Admission Status: ");
                    String newAdmissionStatus = sc.nextLine();

                    try {

                        existingAdmission.setAdmissionDate(Date.valueOf(newDate));
                        existingAdmission.setPaymentStatus(newPaymentStatus);
                        existingAdmission.setAdmissionStatus(newAdmissionStatus);

                        if (admissionDAO.updateAdmission(existingAdmission)) {
                            System.out.println("Admission Updated Successfully!");
                        } else {
                            System.out.println("Admission Update Failed!");
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid Date! Use yyyy-mm-dd format.");
                    }

                    break;

                // 5. Delete Admission
                case 5:

                    System.out.print("Enter Admission ID to Delete: ");
                    int deleteId = sc.nextInt();

                    if (admissionDAO.getAdmissionById(deleteId) == null) {
                        System.out.println("Admission Not Found!");
                    } else if (admissionDAO.deleteAdmission(deleteId)) {
                        System.out.println("Admission Deleted Successfully!");
                    } else {
                        System.out.println("Admission Deletion Failed!");
                    }

                    break;

                // 6. Exit
                case 6:

                    System.out.println("Admission Test Finished!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid Choice! Try Again.");
            }
        }
    }
}
