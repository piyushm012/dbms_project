
package com.admission.admin;

public class AdminDeleteTest {

    public static void main(String[] args) {

        AdminDAO adminDAO = new AdminDAO();

        // Admin ID jise delete karna hai
        int adminId = 4;

        boolean result = adminDAO.deleteAdmin(adminId);

        if (result) {
            System.out.println("Admin Deleted Successfully!");
        } else {
            System.out.println("Admin Delete Failed!");
        }
    }
}
