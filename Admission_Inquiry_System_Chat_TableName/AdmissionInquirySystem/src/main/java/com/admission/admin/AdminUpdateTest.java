
package com.admission.admin;

public class AdminUpdateTest {

    public static void main(String[] args) {

        AdminDAO adminDAO = new AdminDAO();

        // Existing Admin
        Admin admin = adminDAO.getAdminByUsername("Admin123");

        if (admin != null) {

            // Keep existing details unchanged
            admin.setUsername("Admin123");
            admin.setEmail("admin@admission.com");

            boolean result = adminDAO.updateAdmin(admin);

            if (result) {
                System.out.println("Admin Updated Successfully!");
            } else {
                System.out.println("Admin Update Failed!");
            }

        } else {
            System.out.println("Admin Not Found!");
        }
    }
}
