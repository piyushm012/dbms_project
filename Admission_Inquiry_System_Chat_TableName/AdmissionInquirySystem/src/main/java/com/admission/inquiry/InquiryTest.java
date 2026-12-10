
package com.admission.inquiry;

import java.util.List;
import java.util.Scanner;

public class InquiryTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        InquiryDAO inquiryDAO = new InquiryDAO();

        int choice;

        do {

            System.out.println("\n========== INQUIRY MANAGEMENT ==========");
            System.out.println("1. Add Inquiry");
            System.out.println("2. View All Inquiries");
            System.out.println("3. Get Inquiry By ID");
            System.out.println("4. Update Inquiry");
            System.out.println("5. Delete Inquiry");
            System.out.println("6. Exit");
            System.out.println("========================================");

            System.out.print("Enter Your Choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                // Add Inquiry
                case 1:

                    Inquiry newInquiry = new Inquiry();

                    System.out.print("Enter Student ID: ");
                    newInquiry.setStudentId(sc.nextInt());

                    System.out.print("Enter Course ID: ");
                    newInquiry.setCourseId(sc.nextInt());
                    sc.nextLine();

                    System.out.print("Enter Message: ");
                    newInquiry.setMessage(sc.nextLine());

                    newInquiry.setStatus("Pending");

                    boolean added = inquiryDAO.addInquiry(newInquiry);

                    if (added) {
                        System.out.println("Inquiry Added Successfully!");
                    } else {
                        System.out.println("Inquiry Addition Failed!");
                    }

                    break;

                // View All Inquiries
                case 2:

                    List<Inquiry> inquiries = inquiryDAO.getAllInquiries();

                    System.out.println("\nTotal Inquiries: " + inquiries.size());

                    for (Inquiry inquiry : inquiries) {

                        System.out.println("\nInquiry ID: " + inquiry.getInquiryId());
                        System.out.println("Student ID: " + inquiry.getStudentId());
                        System.out.println("Course ID: " + inquiry.getCourseId());
                        System.out.println("Date: " + inquiry.getInquiryDate());
                        System.out.println("Message: " + inquiry.getMessage());
                        System.out.println("Status: " + inquiry.getStatus());

                        System.out.println("-------------------------");
                    }

                    break;

                // Get Inquiry By ID
                case 3:

                    System.out.print("Enter Inquiry ID: ");
                    int searchId = sc.nextInt();

                    Inquiry inquiry = inquiryDAO.getInquiryById(searchId);

                    if (inquiry != null) {

                        System.out.println("\nInquiry Found!");
                        System.out.println("ID: " + inquiry.getInquiryId());
                        System.out.println("Student ID: " + inquiry.getStudentId());
                        System.out.println("Course ID: " + inquiry.getCourseId());
                        System.out.println("Date: " + inquiry.getInquiryDate());
                        System.out.println("Message: " + inquiry.getMessage());
                        System.out.println("Status: " + inquiry.getStatus());

                    } else {
                        System.out.println("Inquiry Not Found!");
                    }

                    break;

                // Update Inquiry
                case 4:

                    System.out.print("Enter Inquiry ID to Update: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();

                    Inquiry inquiryToUpdate = inquiryDAO.getInquiryById(updateId);

                    if (inquiryToUpdate != null) {

                        System.out.print("Enter New Message: ");
                        inquiryToUpdate.setMessage(sc.nextLine());

                        System.out.print("Enter New Status: ");
                        inquiryToUpdate.setStatus(sc.nextLine());

                        boolean updated = inquiryDAO.updateInquiry(inquiryToUpdate);

                        if (updated) {
                            System.out.println("Inquiry Updated Successfully!");
                        } else {
                            System.out.println("Inquiry Update Failed!");
                        }

                    } else {
                        System.out.println("Inquiry Not Found!");
                    }

                    break;

                // Delete Inquiry
                case 5:

                    System.out.print("Enter Inquiry ID to Delete: ");
                    int deleteId = sc.nextInt();

                    Inquiry inquiryToDelete = inquiryDAO.getInquiryById(deleteId);

                    if (inquiryToDelete != null) {

                        boolean deleted = inquiryDAO.deleteInquiry(deleteId);

                        if (deleted) {
                            System.out.println("Inquiry Deleted Successfully!");
                        } else {
                            System.out.println("Inquiry Deletion Failed!");
                        }

                    } else {
                        System.out.println("Inquiry Not Found!");
                    }

                    break;

                // Exit
                case 6:

                    System.out.println("Exiting Inquiry Management System...");
                    break;

                default:

                    System.out.println("Invalid Choice! Please Enter 1 to 6.");
            }

        } while (choice != 6);

        sc.close();
    }
}
