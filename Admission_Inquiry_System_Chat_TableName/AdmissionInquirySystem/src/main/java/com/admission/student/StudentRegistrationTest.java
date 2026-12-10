
package com.admission.student;

public class StudentRegistrationTest {

    public static void main(String[] args) {

        StudentDAO dao = new StudentDAO();

        Student student = new Student();

        student.setStudentName("Rahul Sharma");

        // Unique email for every test run
        String email = "rahul"
                + System.currentTimeMillis()
                + "@example.com";

        student.setEmail(email);
        student.setMobile("9876543210");
        student.setPassword("Test@12345");
        student.setGender("male");
        student.setQualification("12th Pass");
        student.setAddress("Indore, Madhya Pradesh");
        student.setAccountStatus("Active");

        // Registration
        boolean registered = dao.addStudent(student);

        if (registered) {

            System.out.println("Student Registration Successful!");

            // Login verification
            boolean login = dao.validateStudent(
                    email,
                    "Test@12345"
            );

            System.out.println(
                    "Student Login: "
                            + (login ? "Successful" : "Failed")
            );

            // Fetch student
            Student savedStudent =
                    dao.getStudentByEmail(email);

            if (savedStudent != null) {
                System.out.println(
                        "Student ID: "
                                + savedStudent.getStudentId()
                );

                System.out.println(
                        "Student Name: "
                                + savedStudent.getStudentName()
                );

                System.out.println(
                        "Student Email: "
                                + savedStudent.getEmail()
                );
            }

        } else {
            System.out.println("Student Registration Failed!");
        }
    }
}
