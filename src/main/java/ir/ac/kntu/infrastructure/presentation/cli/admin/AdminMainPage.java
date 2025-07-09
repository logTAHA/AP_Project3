package ir.ac.kntu.infrastructure.presentation.cli.admin;

import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.dto.user.UserDto;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.admin.pages.OrderPage;
import ir.ac.kntu.infrastructure.presentation.cli.admin.pages.RequestsPage;

import java.util.Scanner;

public class AdminMainPage {
    private Scanner scanner;
    private RequestsPage requestPage;
    private OrderPage orderPage;


    public AdminMainPage(Scanner scanner) {
        this.scanner = scanner;
        this.orderPage = new OrderPage(scanner);
        this.requestPage = new RequestsPage(scanner);
    }

    public void run() {
        while (true) {
            clear();
            Print.print("Admin Main Page", Print.BLUE);
            Print.print("1. Requests", Print.lightPURPLE);
            Print.print("2. Orders", Print.lightPURPLE);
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
            case "1" -> requestPage.run();
            case "2" -> orderPage.run();
            default -> Print.print("Invalid Input", Print.RED);
        }
    }

    private void clear() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
    }
}
