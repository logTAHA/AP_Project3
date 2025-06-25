package ir.ac.kntu.infrastructure.presentation.cli.user;

import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.shared.NotificationPage;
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
    private SettingPage setting;
    private DiscountPage discount;
    private NotificationPage notification;
    private SubscribePage subscribe;

    public UserMainPage(Scanner scanner) {
        this.scanner = scanner;
        shop = new ShopPage(scanner);
        cart = new CartPage(scanner);
        address = new AddressPage(scanner);
        order = new OrderPage(scanner);
        wallet = new WalletPage(scanner);
        request = new RequestPage(scanner);
        setting = new SettingPage(scanner);
        discount = new DiscountPage(scanner);
        notification = new NotificationPage(scanner);
        subscribe = new SubscribePage(scanner);

    }

    public void run(UserDtoUser user) {
        while (true) {
            try {
                Print.clear();
            } catch (Exception ignored) {}

            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            switch (input) {
                case "1" -> shop.run();
                case "2" -> cart.run(user);
                case "3" -> order.run();
                case "4" -> discount.run();
                case "5" -> wallet.run();
                case "6" -> setting.run();
                case "7" -> address.run(user);
                case "8" -> notification.run();
                case "9" -> request.run();
                case "10" -> subscribe.run();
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
        Print.print("1. Shop", Print.BLUE);
        Print.print("2. Shopping cart", Print.lightSKY);
        Print.print("3. Orders", Print.lightSKY);
        Print.print("4. Discounts", Print.lightSKY);
        Print.print("5. Wallet", Print.lightSKY);
        Print.print("6. Setting", Print.lightSKY);
        Print.print("7. Addresses", Print.lightSKY);
        Print.print("8. Notifications", Print.lightSKY);
        Print.print("9. Request And Support", Print.lightSKY);
        Print.print("10. Subscribe", Print.lightSKY);
        Print.print("q. quit\n", Print.RED);
        Print.printNoEnter("Select an option: ", Print.GRAY);
    }
}
