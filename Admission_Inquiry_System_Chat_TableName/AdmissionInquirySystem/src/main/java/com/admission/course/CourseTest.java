
package com.admission.course;

import java.util.List;
import java.util.Scanner;

public class CourseTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        CourseDAO courseDAO = new CourseDAO();

        int choice;

        System.out.println("Course Management System Started!");

        do {

            System.out.println("\n========== COURSE MANAGEMENT ==========");
            System.out.println("1. Add Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Get Course By ID");
            System.out.println("4. Update Course");
            System.out.println("5. Delete Course");
            System.out.println("6. Exit");
            System.out.println("=======================================");

            System.out.print("Enter Your Choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                // Add Course
                case 1:

                    Course newCourse = new Course();

                    System.out.print("Enter Course Name: ");
                    newCourse.setCourseName(sc.nextLine());

                    System.out.print("Enter Description: ");
                    newCourse.setCourseDescription(sc.nextLine());

                    System.out.print("Enter Course Fees: ");
                    newCourse.setCourseFees(sc.nextDouble());
                    sc.nextLine();

                    System.out.print("Enter Duration: ");
                    newCourse.setDuration(sc.nextLine());

                    System.out.print("Enter Status: ");
                    newCourse.setCourseStatus(sc.nextLine());

                    boolean added = courseDAO.addCourse(newCourse);

                    if (added) {
                        System.out.println("Course Added Successfully!");
                    } else {
                        System.out.println("Course Addition Failed!");
                    }

                    break;

                // View All Courses
                case 2:

                    List<Course> courses = courseDAO.getAllCourses();

                    System.out.println("\nTotal Courses: " + courses.size());

                    for (Course course : courses) {

                        System.out.println("\nCourse ID: " + course.getCourseId());
                        System.out.println("Course Name: " + course.getCourseName());
                        System.out.println("Description: " + course.getCourseDescription());
                        System.out.println("Fees: " + course.getCourseFees());
                        System.out.println("Duration: " + course.getDuration());
                        System.out.println("Status: " + course.getCourseStatus());

                        System.out.println("-------------------------");
                    }

                    break;

                // Get Course By ID
                case 3:

                    System.out.print("Enter Course ID: ");
                    int searchId = sc.nextInt();

                    Course course = courseDAO.getCourseById(searchId);

                    if (course != null) {

                        System.out.println("\nCourse Found!");
                        System.out.println("ID: " + course.getCourseId());
                        System.out.println("Name: " + course.getCourseName());
                        System.out.println("Description: " + course.getCourseDescription());
                        System.out.println("Fees: " + course.getCourseFees());
                        System.out.println("Duration: " + course.getDuration());
                        System.out.println("Status: " + course.getCourseStatus());

                    } else {
                        System.out.println("Course Not Found!");
                    }

                    break;

                // Update Course
                case 4:

                    System.out.print("Enter Course ID to Update: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();

                    Course courseToUpdate = courseDAO.getCourseById(updateId);

                    if (courseToUpdate != null) {

                        System.out.print("Enter New Course Name: ");
                        courseToUpdate.setCourseName(sc.nextLine());

                        System.out.print("Enter New Description: ");
                        courseToUpdate.setCourseDescription(sc.nextLine());

                        System.out.print("Enter New Fees: ");
                        courseToUpdate.setCourseFees(sc.nextDouble());
                        sc.nextLine();

                        System.out.print("Enter New Duration: ");
                        courseToUpdate.setDuration(sc.nextLine());

                        System.out.print("Enter New Status: ");
                        courseToUpdate.setCourseStatus(sc.nextLine());

                        boolean updated = courseDAO.updateCourse(courseToUpdate);

                        if (updated) {
                            System.out.println("Course Updated Successfully!");
                        } else {
                            System.out.println("Course Update Failed!");
                        }

                    } else {
                        System.out.println("Course Not Found!");
                    }

                    break;

                // Delete Course
                case 5:

                    System.out.print("Enter Course ID to Delete: ");
                    int deleteId = sc.nextInt();

                    Course courseToDelete = courseDAO.getCourseById(deleteId);

                    if (courseToDelete != null) {

                        boolean deleted = courseDAO.deleteCourse(deleteId);

                        if (deleted) {
                            System.out.println("Course Deleted Successfully!");
                        } else {
                            System.out.println("Course Deletion Failed!");
                        }

                    } else {
                        System.out.println("Course Not Found!");
                    }

                    break;

                // Exit
                case 6:

                    System.out.println("Exiting Course Management System...");
                    break;

                default:

                    System.out.println("Invalid Choice! Please Enter 1 to 6.");
            }

        } while (choice != 6);

        sc.close();
    }
}
