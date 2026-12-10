
package com.admission.admin;

import java.util.Scanner;

public class AdminLoginTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        AdminDAO adminDAO = new AdminDAO();

        boolean result = adminDAO.validateAdmin(username, password);

        if (result) {
            System.out.println("Admin Login Successful!");
        } else {
            System.out.println("Invalid Username or Password!");
        }

        scanner.close();
    }
}
