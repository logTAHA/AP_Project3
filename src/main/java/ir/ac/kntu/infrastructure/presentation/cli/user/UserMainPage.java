package ir.ac.kntu.infrastructure.presentation.cli.user;

import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.user.pages.*;

import java.util.Scanner;

public class UserMainPage {
    private Scanner scanner;
    private ShopPage shop;
    private CartPage cart;
    private AddressPage address;
    private OrderPage order;
    private WalletPage wallet;
    private RequestPage request;

    public UserMainPage(Scanner scanner) {
        this.scanner = scanner;
        shop = new ShopPage(scanner);
        cart = new CartPage(scanner);
        address = new AddressPage(scanner);
        order = new OrderPage(scanner);
        wallet = new WalletPage(scanner);
        request = new RequestPage(scanner);
    }

    public void run(UserDtoUser user) {
        while (true) {
            // clear
            try {
                Print.clearUserHeader(user.getName(), user.getBalance(), user.getRole());
            } catch (Exception ignored) {}
            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            switch (input) {
                case "a" -> shop.run(user);
                case "b" -> cart.run(user);
                case "c" -> setting();
                case "d" -> address.run(user);
                case "o" -> order.run();
                case "w" -> wallet.run();
                case "r" -> request.run();
                default -> {
                    Print.print("Invalid Input", Print.RED);
                    try {
                        Print.waitForKey();
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    private void printOptions() {
        Print.print("Select an option:\n", Print.WHITE);
        Print.print("a. Shop", Print.BLUE);
        Print.print("b. Shopping cart", Print.lightSKY);
        Print.print("o. Orders", Print.lightSKY);
        Print.print("w. Wallet", Print.lightSKY);
        Print.print("c. Setting", Print.lightSKY);
        Print.print("d. Addresses", Print.lightSKY);
        Print.print("r. Request And Support", Print.lightSKY);
        Print.print("q. quit", Print.RED);
        Print.printNoEnter("Select an option: ", Print.GRAY);
    }

    private void setting() {
        Print.print("setting", Print.WHITE);
    }
}
