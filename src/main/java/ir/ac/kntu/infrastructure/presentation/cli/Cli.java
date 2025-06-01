package ir.ac.kntu.infrastructure.presentation.cli;

import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.seller.SellerMainPage;
import ir.ac.kntu.infrastructure.presentation.cli.user.UserMainPage;

import java.io.IOException;
import java.util.Scanner;

public class Cli {
    private UserDtoUser user = null;
    private UserController userController = UserController.getInstance();

    private static final Scanner scanner = new Scanner(System.in);

    private boolean loginPage() {
        while (true) {
            try {Print.clear();} catch (Exception ignored) {}
            Print.printNoEnter("Login(1) , Sign Up(2) , Register Shop(3) or quit(q): ", Print.WHITE);
            String input = scanner.nextLine().trim().toLowerCase();

            if (operatorRegisterOrSignUp(input)) {
                continue;
            }

            switch (input) {
                case "1":
                    boolean result = false;
                    try {result = signIn();} catch (Exception ignored) {}
                    if (result) {
                        return true;
                    }
                    continue;
                case "q":
                    try {Print.waitForKey();} catch (Exception ignore) {}
                    return false;
                default:
                    Print.print("Just enter 1 or 2 or 3 or q!", Print.RED);
                    try {Print.waitForKey();} catch (Exception ignore) {}
            }
        }
    }

    private boolean operatorRegisterOrSignUp(String input) {
        if ("2".equals(input)) {
            signup();
            return true;
        } else if ("3".equals(input)) {
            registerShop();
            return true;
        }
        return false;
    }

    private boolean signIn() {
        try {Print.clear();} catch (Exception ignore) {}
        Print.print("Sign In\n", Print.GRAY);

        Print.printNoEnter("Username(email,number): ", Print.lightSKY);
        String username = scanner.nextLine().trim();
        Print.printNoEnter("password: ", Print.lightSKY);
        String password = scanner.nextLine().trim();
        try {user = userController.login(username, password);} catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            try {Print.waitForKey();} catch (Exception ignored) {}
            return false;
        }
        return user != null;
    }

    private void signup() {
        try {Print.clear();} catch (Exception ignore) {}
        Print.print("Sign Up\n", Print.GRAY);

        String name = prompt("Full Name");
        String username = prompt("Username");
        String email = prompt("Email");
        String number = prompt("Number");
        String password = prompt("password");
        String confirmPass = prompt("confirm password");

        if (!password.equals(confirmPass)) {
            Print.print("Password and confirmation do not match.", Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (IOException | InterruptedException e) {/**/}
            return;
        }

        sendSignUpRequest(username, password, email, number, name);
    }

    private void registerShop() {
        try {Print.clear();} catch (Exception ignore) {}
        Print.print("Register Shop\n", Print.GRAY);
        String name = prompt("Full Name");
        String username = prompt("Username");
        String email = prompt("Email");
        String number = prompt("Number");
        String password = prompt("password");
        String confirmPass = prompt("confirm password");
        if (!password.equals(confirmPass)) {
            Print.print("Password and confirmation do not match.", Print.YELLOW);
            try {Print.waitForKey();} catch (Exception ignore) {}
            return;
        }
        Print.print("Shop Details\n", Print.GRAY);
        String shopName = prompt("Shop Name");
        String nationalCode = prompt("National Code");
        sendRegisterRequest(username, password, email, number, name, shopName, nationalCode);
    }

    private void sendRegisterRequest(String username, String password, String email, String number, String name, String shopName, String nationalCode) {
        boolean success;
        try {success = userController.registerShop(username, password, email, number, name, shopName, nationalCode);} catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.YELLOW);
            try {Print.waitForKey();} catch (Exception ignored) {}
            return;
        }
        if (success) {
            Print.print("signed up successfully " + username + " now you can login", Print.GREEN);
            try {Print.waitForKey();} catch (Exception ignored) {}
        }
    }

    private void sendSignUpRequest(String username, String password, String email, String number, String name) {
        boolean success;
        try {success = userController.signup(username, password, email, number, name);} catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.YELLOW);
            try {Print.waitForKey();} catch (Exception ignored) {}
            return;
        }
        if (success) {
            Print.print("signed up successfully " + username + " now you can login", Print.GREEN);
            try {Print.waitForKey();} catch (Exception ignored) {}
        }
    }

    private String prompt(String label) {
        Print.printNoEnter(label + ": ", Print.lightSKY);
        return scanner.nextLine().trim();
    }

    // main
    public void run() {
        if (!loginPage()) {
            return;
        }

        if ("user".equals(user.getRole())) {
            UserMainPage userUi = new UserMainPage(scanner);
            userUi.run(user);
        }

        if ("seller".equals(user.getRole())) {
            SellerMainPage sellerUi = new SellerMainPage();
            sellerUi.run(user, scanner);
        }
    }
}
