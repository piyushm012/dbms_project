package com.admission.admin;

/**
 * Creates the default development admin if it does not exist, or resets
 * its password when the account already exists. Run this class once.
 */
public class AdminPasswordSetup {

    private static final String USERNAME = "Admin123";
    private static final String PASSWORD = "Admin@123";
    private static final String EMAIL = "admin@admission.com";

    public static void main(String[] args) {
        AdminDAO adminDAO = new AdminDAO();

        try {
            Admin existingAdmin = adminDAO.getAdminByUsername(USERNAME);
            boolean success;

            if (existingAdmin != null) {
                success = adminDAO.updateAdminPassword(
                        existingAdmin.getAdminId(), PASSWORD);
            } else {
                Admin admin = new Admin();
                admin.setUsername(USERNAME);
                admin.setPassword(PASSWORD);
                admin.setEmail(EMAIL);
                success = adminDAO.addAdmin(admin);
            }

            if (success) {
                System.out.println("Admin account is ready.");
                System.out.println("Username: " + USERNAME);
                System.out.println("Password: " + PASSWORD);
                System.out.println("Now login using these credentials on the Admin tab.");
            } else {
                System.out.println("Admin setup failed. Check database connection, admin table, and whether the email is already used.");
            }
        } catch (Exception e) {
            System.out.println("Admin setup failed. Check your MySQL connection and admin table.");
            e.printStackTrace();
        }
    }
}
