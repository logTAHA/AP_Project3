package ir.ac.kntu.infrastructure.presentation.cli.seller;

import ir.ac.kntu.application.controller.RequestController;
import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.dto.user.UserDto;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.seller.pages.*;
import ir.ac.kntu.infrastructure.presentation.cli.shared.NotificationPage;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class SellerMainPage {
    private RequestController reqCon = RequestController.getInstance();
    private UserController userCon = UserController.getInstance();
    private Scanner scanner;
    private SellerProducts sellerProducts;
    private AddProduct addProduct;
    private AddressPage addressPage;
    private WalletPage walletPage;
    private OrderPage orderPage;
    private NotificationPage notifPage;

    public SellerMainPage(Scanner scanner) {
        this.scanner = scanner;
        sellerProducts = new SellerProducts(scanner);
        addProduct = new AddProduct(scanner);
        addressPage = new AddressPage(scanner);
        walletPage = new WalletPage(scanner);
        orderPage = new OrderPage(scanner);
        notifPage = new NotificationPage(scanner);
    }

    public void run(UserDto user) {
        if (user == null) {
            Print.print("Error to get user", Print.RED);
            return;
        }

        if (user.isVerified()) {
            runVerified();
        } else {
            runNotVerified();
        }
    }

    private void runVerified() {
        while (true) {
            try {
                Print.clear();
            } catch (Exception ignored) {}
            printOptions1();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            optionOperator1(input);
        }
    }

    private void printOptions1() {
        Print.print("1. My Products", Print.lightSKY);
        Print.print("2. Add Product", Print.lightSKY);
        Print.print("3. Address", Print.lightSKY);
        Print.print("4. Wallet", Print.lightSKY);
        Print.print("5. Orders", Print.lightSKY);
        Print.print("6. Notifications", Print.lightSKY);
        Print.print("q. Sign Out\n", Print.RED);
        Print.printNoEnter("Enter an option: ", Print.GRAY);
    }

    private void optionOperator1(String input) {
        switch (input) {
            case "1" -> sellerProducts.run();
            case "2" -> addProduct.run();
            case "3" -> addressPage.run();
            case "4" -> walletPage.run();
            case "5" -> orderPage.run();
            case "6" -> notifPage.run();
            default -> {
                Print.print("Invalid Input", Print.RED);
                try {
                    Print.waitForKey();
                } catch (Exception ignored) {}
            }
        }
    }

    private void runNotVerified() {
        while(true) {
            try {
                Print.clear();
            } catch (Exception ignored) {}
            Print.print("your shop registered", Print.GREEN);
            Print.print("your request: ", Print.WHITE);
            List<Request> requests;
            try {
                requests = reqCon.getRequests();
            } catch (Exception e) {
                Print.print("Error: " + e, Print.RED);
                return;
            }
            if (requests.isEmpty()) {
                Print.print("Error happened", Print.YELLOW);
                return;
            }
            printRequests(requests);

            printOptions2();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            optionOperator2(input);
        }
    }

    private void printRequests(List<Request> requests) {
        for (Request request : requests) {
            Print.print("\n------------------------------------------------------", Print.GRAY);
            Print.print("Request ID: " + request.getId(), Print.WHITE);
            Print.print("Request Type: " + request.getType(), Print.WHITE);
            String statusColor = switch (request.getStatus()) {
                case "pending", "pre_response_sent" -> Print.YELLOW;
                case "accepted" -> Print.GREEN;
                case "rejected" -> Print.RED;
                default -> Print.MAGENTA;
            };
            Print.print("\nRequest Status: " + request.getStatus() + "\n", statusColor);
            Print.print("Request Message:\n" + request.getMessage(), Print.GRAY);
            if (request.getResponse() != null) {
                Print.print("Request Response:\n" + request.getResponse(), Print.WHITE);
            }
            Print.print("Create Time: " + request.getCreateTime(), Print.GRAY);
            if (request.getResponseTime() != null) {
                Print.print("Response Time: " + request.getResponseTime(), Print.GRAY);
            }
        }
        requests.sort(Comparator.comparing(Request::getCreateTime, Comparator.reverseOrder()));
    }

    private void printOptions2() {
        Print.print("Options:", Print.WHITE);
        Print.print("1. Change Shop Name", Print.lightSKY);
        Print.print("2. Change National Name", Print.lightSKY);
        Print.print("3. Add New Request to review shop", Print.lightSKY);
        Print.print("q. Back\n", Print.RED);
        Print.printNoEnter("Enter your choice: ", Print.GRAY);
    }

    private void optionOperator2(String input) {
        switch (input) {
            case "1" -> changeShopName();
            case "2" -> changeNationalName();
            case "3" -> addNewRequest();
            default -> Print.print("Invalid option", Print.RED);
        }
    }

    private void addNewRequest() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
        Print.printNoEnter("Enter your message for request (optional): ", Print.WHITE);
        String message = scanner.nextLine().trim();
        try {
            userCon.newVerifyShopRequest(message);
            Print.print("Successfully added request", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void changeNationalName() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
        Print.printNoEnter("Enter your new national code: ", Print.WHITE);
        String nationalCode = scanner.nextLine().trim();
        try {
            userCon.changeNationalCode(nationalCode);
            Print.print("Successfully changed national code", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void changeShopName() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
        Print.printNoEnter("Enter your new shop name: ", Print.WHITE);
        String newShopName = scanner.nextLine().trim();
        try {
            userCon.changeShopName(newShopName);
            Print.print("Successfully changed shop name", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}
