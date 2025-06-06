package ir.ac.kntu.infrastructure.presentation.cli.admin;

import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.admin.pages.AuthenticationPage;
import ir.ac.kntu.infrastructure.presentation.cli.admin.pages.OrderPage;
import ir.ac.kntu.infrastructure.presentation.cli.admin.pages.RequestsPage;

import java.util.Scanner;

public class AdminMainPage {
    private Scanner scanner;
    private AuthenticationPage authPage;
    private RequestsPage requestPage;
    private OrderPage orderPage;

    public AdminMainPage(Scanner scanner) {
        this.scanner = scanner;
        this.authPage = new AuthenticationPage(scanner);
        this.requestPage = new RequestsPage(scanner);
        this.orderPage = new OrderPage(scanner);
    }

    public void run() {
        while (true) {
            clear();
            Print.print("Admin Main Page", Print.BLUE);
            Print.print("1. Authentication Requests", Print.lightPURPLE);
            Print.print("2. Requests", Print.lightPURPLE);
            Print.print("3. Orders", Print.lightPURPLE);
            Print.print("q. quit\n", Print.RED);
            Print.printNoEnter("\nEnter your choice: ", Print.GRAY);

            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            operator(input);
        }
    }

    private void operator(String input) {
        switch (input) {
            case "1" -> authPage.run();
            case "2" -> requestPage.run();
            case "3" -> orderPage.run();
            default -> Print.print("Invalid Input", Print.RED);
        }
    }

    private void clear() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
    }
}
