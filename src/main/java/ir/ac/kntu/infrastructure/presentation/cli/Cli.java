package ir.ac.kntu.infrastructure.presentation.cli;

import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.admin.AdminMainPage;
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
            try {
                Print.clear();
            } catch (Exception ignored) {}
            Print.printNoEnter("Login(1) , Sign Up(2) , Register Shop(3) or quit(q): ", Print.WHITE);
            String input = scanner.nextLine().trim().toLowerCase();

            if (operatorRegisterOrSignUp(input)) {
                continue;
            }

            switch (input) {
                case "1":
                    boolean result = false;
                    try {
                        result = signIn();
                    } catch (Exception ignored) {}
                    if (result) {
                        return true;
                    }
                    continue;
                case "q":
                    return false;
                default:
                    Print.print("Just enter 1 or 2 or 3 or q!", Print.RED);
                    try {
                        Print.waitForKey();
                    } catch (Exception ignored) {}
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
        try {
            Print.clear();
        } catch (Exception ignore) {}
        Print.print("Sign In\n", Print.GRAY);

        Print.printNoEnter("Username(email,number): ", Print.lightSKY);
        String username = scanner.nextLine().trim();
        Print.printNoEnter("password: ", Print.lightSKY);
        String password = scanner.nextLine().trim();
        try {
            user = userController.login(username, password);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return false;
        }
        return user != null;
    }

    private void signup() {
        try {
            Print.clear();
        } catch (Exception ignore) {}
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
        UserDtoUser newUser = new UserDtoUser();
        newUser.setName(name);
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setNumber(number);
        sendSignUpRequest(newUser, password);
    }

    private void registerShop() {
        try {
            Print.clear();
        } catch (Exception ignore) {}
        Print.print("Register Shop (after verification can't change shop name and national code)\n", Print.WHITE);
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
            } catch (Exception ignored) {}
            return;
        }
        Print.print("Shop Details\n", Print.GRAY);
        String shopName = prompt("Shop Name");
        String nationalCode = prompt("National Code");
        UserDtoUser newUser = new UserDtoUser();
        setUserDetailOne(name,username,email,newUser);
        setUserDetailTwo(number, shopName, nationalCode, newUser);
        sendRegisterRequest(newUser, password);
    }

    private void setUserDetailOne(String name, String username, String email, UserDtoUser user) {
        user.setName(name);
        user.setUsername(username);
        user.setEmail(email);
    }

    private void setUserDetailTwo(String number, String shopName, String nationalCode, UserDtoUser user) {
        user.setNationalCode(nationalCode);
        user.setNumber(number);
        user.setShopName(shopName);
    }

    private void sendRegisterRequest(UserDtoUser user, String password) {
        boolean success;
        try {
            success = userController.registerShop(user, password);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }
        if (success) {
            Print.print("signed up successfully " + user.getUsername() + " now you can login", Print.GREEN);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
        }
    }

    private void sendSignUpRequest(UserDtoUser user, String password) {
        boolean success;
        try {
            success = userController.signup(user, password);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }
        if (success) {
            Print.print("signed up successfully " + user.getUsername() + " now you can login", Print.GREEN);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
        }
    }

    private String prompt(String label) {
        Print.printNoEnter(label + ": ", Print.lightSKY);
        return scanner.nextLine().trim();
    }

    // main
    public void run() {
        while (true) {
            if (!loginPage()) {
                return;
            }

            if ("user".equals(user.getRole())) {
                UserMainPage userUi = new UserMainPage(scanner);
                userUi.run(user);
            }

            if ("seller".equals(user.getRole())) {
                SellerMainPage sellerUi = new SellerMainPage(scanner);
                sellerUi.run(user);
            }

            if ("admin".equals(user.getRole())) {
                AdminMainPage adminUi = new AdminMainPage(scanner);
                adminUi.run();
            }
        }
    }
}
