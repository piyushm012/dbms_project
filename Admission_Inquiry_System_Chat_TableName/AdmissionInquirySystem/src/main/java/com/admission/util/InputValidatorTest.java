
package com.admission.util;

public class InputValidatorTest {

    public static void main(String[] args) {

        System.out.println("===== InputValidator Test Started =====");

        // Name Tests
        System.out.println("\n--- Name Tests ---");

        System.out.println("English Name: "
                + InputValidator.isValidName("Rahul Kumar"));

        System.out.println("Hyphen Name: "
                + InputValidator.isValidName("Amit-Kumar"));

        System.out.println("Apostrophe Name: "
                + InputValidator.isValidName("O'Brian"));

        System.out.println("Hindi Name: "
                + InputValidator.isValidName("राहुल शर्मा"));

        System.out.println("Invalid Name: "
                + InputValidator.isValidName("12345"));

        System.out.println("Empty Name: "
                + InputValidator.isValidName(""));

        // Email Tests
        System.out.println("\n--- Email Tests ---");

        System.out.println("Valid Email: "
                + InputValidator.isValidEmail("rahul@gmail.com"));

        System.out.println("Invalid Email: "
                + InputValidator.isValidEmail("rahulgmail.com"));

        // Mobile Tests
        System.out.println("\n--- Mobile Tests ---");

        System.out.println("Valid Mobile: "
                + InputValidator.isValidMobile("9876543210"));

        System.out.println("Invalid Mobile: "
                + InputValidator.isValidMobile("12345"));

        // Password Tests
        System.out.println("\n--- Password Tests ---");

        System.out.println("Valid Password: "
                + InputValidator.isValidPassword("Rahul@123"));

        System.out.println("Invalid Password: "
                + InputValidator.isValidPassword("123"));

        // ID Tests
        System.out.println("\n--- ID Tests ---");

        System.out.println("Valid ID: "
                + InputValidator.isValidId(5));

        System.out.println("Invalid ID: "
                + InputValidator.isValidId(-1));

        // Fees Tests
        System.out.println("\n--- Fees Tests ---");

        System.out.println("Valid Fees: "
                + InputValidator.isValidFees(25000));

        System.out.println("Invalid Fees: "
                + InputValidator.isValidFees(-500));

        System.out.println("Invalid Infinite Fees: "
                + InputValidator.isValidFees(Double.POSITIVE_INFINITY));

        System.out.println("\n===== InputValidator Test Completed =====");
    }
}
