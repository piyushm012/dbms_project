
package com.admission.admin;

public class AdminDetailsTest {

    public static void main(String[] args) {

        AdminDAO adminDAO = new AdminDAO();

        Admin admin = adminDAO.getAdminByUsername("Admin123");

        if (admin != null) {

            System.out.println("Admin Details Found!");
            System.out.println("----------------------");

            System.out.println("Admin ID: " + admin.getAdminId());
            System.out.println("Username: " + admin.getUsername());
            System.out.println("Email: " + admin.getEmail());

        } else {

            System.out.println("Admin Not Found!");
        }
    }
}
