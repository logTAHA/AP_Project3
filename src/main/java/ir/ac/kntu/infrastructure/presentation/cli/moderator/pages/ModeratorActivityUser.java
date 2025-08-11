package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ModeratorActivityUser {
    private Scanner scanner;

    public ModeratorActivityUser(Scanner scanner) {
        this.scanner = scanner;
        decFormatter = new DecimalFormat("#,##0.#");
        modCon = ModeratorController.getInstance();
    }

    private Map<User, List<Order>> users;
    private ModeratorController modCon;
    private int month = 1;
    private DecimalFormat decFormatter;
    private LocalDate start;
    private LocalDate today;

    public void run() {
        month = 1;
        while (true) {
            Print.clear();

            if (!updateUsers(month)) {
                return;
            }

            printUsers();

            printOptions();
            String input = scanner.nextLine().trim();
            if ("q".equalsIgnoreCase(input)) {
                return;
            }

            optionOperator(input);
        }
    }

    private void optionOperator(String input) {
        if ("a".equalsIgnoreCase(input)) {
            changeMonth();
            return;
        }

        User user = users.keySet().stream().filter(u -> input.equals(String.valueOf(u.getUserId())) ||
                input.equals(u.getEmail()) || input.equals(u.getNumber()) || input.equals(u.getUsername()))
                .findFirst().orElse(null);

        if (user == null) {
            Print.print("No user found with this query: '" + input + "'", Print.RED);
            Print.waitForKey();
            return;
        }

        userFullPage(user, users.get(user));
    }

    private void changeMonth() {
        Print.clear();
        Print.printNoEnter("\nenter new month value (0 is all time): ", Print.GRAY);
        String input = scanner.nextLine().trim();
        try {
            month = Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid month value", Print.RED);
            Print.waitForKey();
        }
    }

    private void printOptions() {
        Print.print("\nselect user by any identity info", Print.WHITE);

        Print.printNoEnter("a. change month ", Print.WHITE);

        if (month > 0) {
            today = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
            start = today.withDayOfMonth(1).minusMonths(month-1);
            Print.print("(reports: " + month + " month ago till now, " + start + " till " + today + ")", Print.lightSKY);
        } else {
            Print.print("(reports: all time)", Print.BLUE);
        }
        Print.print("q. back\n", Print.RED);

        Print.printNoEnter("Enter your option: ", Print.GRAY);
    }

    private void printUsers() {
        if (users == null || users.isEmpty()) {
            Print.print("No seller found", Print.YELLOW);
            return;
        }

        Print.print("Users:", Print.CYAN);

        for (User user : users.keySet()) {
            Print.printNoEnter("  id: " + user.getUserId(), Print.WHITE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.printNoEnter("name: " + user.getName() + " , email: " + user.getEmail(), Print.lightPURPLE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.print("total spent: " + decFormatter.format(calculateTotalSpent(users.get(user))), Print.BLUE);
        }
    }

    private double calculateTotalSpent(List<Order> orders) {
        return orders.stream().mapToDouble(o -> (o.getTotalPrice() + o.getSendPrice()) - o.getDiscountAmount()).sum();
    }

    private boolean updateUsers(int month) {
        try {
            users = modCon.getUsers(month);
            return true;
        } catch (Exception e) {
            Print.print("Error" + e.getMessage(), Print.RED);
            Print.waitForKey();
            return false;
        }
    }

    /// ///////////////////////////////////////////////////////////////////////////////
    private void userFullPage(User user, List<Order> products) {
        Print.clear();
        // seller info
        today = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
        start = today.withDayOfMonth(1).minusMonths(month-1);
        Print.printNoEnter("user id: " + user.getUserId(), Print.WHITE);
        Print.printNoEnter(" | ", Print.GRAY);
        Print.print("username: : " + user.getUsername(), Print.WHITE);
        Print.printNoEnter("name: " + user.getName(), Print.lightSKY);
        Print.printNoEnter(" | ", Print.GRAY);
        Print.print("email: " + user.getEmail(), Print.lightSKY);
        Print.printNoEnter("\ntotal spent: " + decFormatter.format(calculateTotalSpent(products)), Print.BLUE);
        if (month > 0) {
            Print.print(" (report is from " + start + " to " + today + ")", Print.lightPURPLE);
        } else {
            Print.print(" (report is from all time)", Print.lightPURPLE);
        }

        if (products.isEmpty()) {
            Print.print("\nno order submitted yet", Print.YELLOW);
        } else {
            printUserOrders(products);
        }
        fullPageOptionOperator(user.getUserId());
    }

    private void printUserOrders(List<Order> orders) {
        Print.print("\nproducts in orders:", Print.WHITE);
        for (Order order : orders) {
            Print.printNoEnter("  order id: " + order.getId(), Print.BLUE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.print("amount: " + decFormatter.format(order.getTotalPrice() + order.getSendPrice() - order.getDiscountAmount()), Print.WHITE);
        }
    }

    private void fullPageOptionOperator(int userId) {
        Print.print("\na. give a discount", Print.WHITE);
        Print.print("b. subscribe user to plus", Print.WHITE);
        Print.print("q. back\n", Print.RED);

        Print.printNoEnter("Enter your option: ", Print.GRAY);
        String input = scanner.nextLine().trim().toLowerCase();
        switch (input) {
            case "q" -> {}
            case "a" -> giftDiscount(userId);
            case "b" -> giftSubscribe(userId);
            default -> {
                Print.print("Invalid option", Print.RED);
                Print.waitForKey();
            }
        }
    }

    private void giftSubscribe(int userId) {
        Print.print(String.valueOf(userId), Print.WHITE);
    }

    private void giftDiscount(int userId) {
        Print.print(String.valueOf(userId), Print.WHITE);
    }


}