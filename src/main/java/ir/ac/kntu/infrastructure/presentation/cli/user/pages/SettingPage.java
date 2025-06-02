package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.util.Scanner;

public class SettingPage {
    private Scanner scanner;
    private UserController userCon = UserController.getInstance();

    public SettingPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            try {
                Print.clear();
            } catch (Exception ignored) {}

            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            optionOperator(input);
        }
    }

    private void printOptions() {
        Print.print("Options:", Print.WHITE);
        Print.print("1. Change Name", Print.lightSKY);
        Print.print("2. Change Number", Print.lightSKY);
        Print.print("3. Change Email", Print.lightSKY);
        Print.print("4. Change Password", Print.lightSKY);
        Print.print("q. Back\n", Print.RED);
        Print.printNoEnter("Enter your choice: ", Print.GRAY);
    }

    private void optionOperator(String input) {
        switch (input) {
            case "1" -> changeName();
            case "2" -> changeNumber();
            case "3" -> changeEmail();
            case "4" -> changePassword();
            default -> Print.print("Invalid option", Print.RED);
        }
    }

    private void changePassword() {
        try {
            Print.clear();
        } catch (Exception ignored) {}

        Print.print("Change Password", Print.WHITE);

        Print.printNoEnter("Enter new password: ", Print.GRAY);
        String password = scanner.nextLine().trim();
        Print.printNoEnter("Confirm password: ", Print.GRAY);
        String confirmPass = scanner.nextLine().trim();

        if (!password.equals(confirmPass)) {
            Print.print("Password does not match", Print.RED);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }

        try {
            userCon.changePassword(password);
            Print.print("Password changed successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void changeEmail() {
        try {
            Print.clear();
        } catch (Exception ignored) {}

        Print.print("Change Email", Print.WHITE);

        Print.printNoEnter("Enter new email: ", Print.GRAY);
        String email = scanner.nextLine().trim();

        try {
            userCon.changeEmail(email);
            Print.print("Email changed successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void changeNumber() {
        try {
            Print.clear();
        } catch (Exception ignored) {}

        Print.print("Change Number", Print.WHITE);

        Print.printNoEnter("Enter new phone-number: ", Print.GRAY);
        String number = scanner.nextLine().trim();

        try {
            userCon.changeNumber(number);
            Print.print("Phone-Number changed successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void changeName() {
        try {
            Print.clear();
        } catch (Exception ignored) {}

        Print.print("Change Name", Print.WHITE);

        Print.printNoEnter("Enter new name: ", Print.GRAY);
        String name = scanner.nextLine().trim();

        try {
            userCon.changeName(name);
            Print.print("Name changed successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}
