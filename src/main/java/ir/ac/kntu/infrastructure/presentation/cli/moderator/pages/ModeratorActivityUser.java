package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;

import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ModeratorActivityUser {
    private Scanner scanner;

    public ModeratorActivityUser(Scanner scanner) {
        this.scanner = scanner;
        decFormatter = new DecimalFormat("#,##0.#");
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        modCon = ModeratorController.getInstance();
    }

    private Map<User, List<Order>> users;
    private ModeratorController modCon;
    private int month = 1;
    private DecimalFormat decFormatter;
    private DateTimeFormatter dateFormatter;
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
        Print.clear();
        Print.printNoEnter("How many months do you want for user's subscription? ", Print.WHITE);
        String input = scanner.nextLine().trim();
        int month;
        try {
            month = Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid number", Print.RED);
            return;
        }

        Print.printNoEnter("\nAre you sure you want to subscribe user " + userId + " for " + month + " months? [default n]: ", Print.YELLOW);
        input = scanner.nextLine().trim().toLowerCase();
        if (!"y".equals(input)) {
            Print.print("operation canceled", Print.WHITE);
            Print.waitForKey();
            return;
        }
        Print.print("\nyour message to user for this gift subscription", Print.WHITE);
        Print.printNoEnter("(type \\n for next line | can let it empty by pressing enter): ", Print.WHITE);
        input = scanner.nextLine().trim().replaceAll("\\\\n", "\n");

        try {
            modCon.giftSubscribe(userId, month, input);
            Print.print("\nSubscribed successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("\nError: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private void giftDiscount(int userId) {
        Print.clear();
        Print.printNoEnter("\n",Print.WHITE);

        Discount discount = getDiscount(userId);

        if (discount == null) {
            return;
        }
        Print.printNoEnter("\nYour message (you can let it empty by press enter): ",Print.WHITE);
        String message = scanner.nextLine().trim();

        Print.printNoEnter("Are you sure you want to send gift for user " + userId + "? [default n]: ", Print.YELLOW);
        if (!"y".equals(scanner.nextLine().trim())) {
            Print.print("operation canceled", Print.RED);
            Print.waitForKey();
            return;
        }

        try {
            modCon.giftDiscount(discount, message);
            Print.print("\ndiscount send successfully",Print.GREEN);
        } catch (Exception e) {
            Print.print("\nError: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private Discount getDiscount(int userId) {
        Discount discount = new Discount();

        discount.setUserId(userId);

        Print.printNoEnter("\n1. fixed | 2. percentage | q. back\nSelect discount type: ", Print.BLUE);
        String input = scanner.nextLine().trim();
        if ("1".equals(input)) {
            discount.setDiscountType("fixed");
        } else if ("2".equals(input)) {
            discount.setDiscountType("percentage");
        } else if ("q".equals(input)) {
            return null;
        } else {
            Print.print("Invalid option", Print.RED);
            Print.waitForKey();
            return null;
        }

        if (!getDiscountValue(discount)) {
            return null;
        }

        if (!getOrderAmountLimits(discount)) {
            return null;
        }

        if (!getExtraDiscountInfo(discount)) {
            return null;
        }

        return discount;
    }

    private boolean getDiscountValue(Discount discount) {
        Print.printNoEnter("discount value (',' allowed as decimal separator): ", Print.lightSKY);
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim().replaceAll(",", ""));
        } catch (Exception e) {
            Print.print("Invalid number", Print.RED);
            return false;
        }
        if (amount < 0 || ("percentage".equals(discount.getDiscountType()) && amount > 100D)) {
            Print.print("percentage is between 0 and 100", Print.RED);
            return false;
        }
        discount.setDiscountValue(amount);
        return true;
    }

    private boolean getOrderAmountLimits(Discount discount) {
        Print.printNoEnter("\nmin order amount (0 for no limit | ',' allowed): ", Print.WHITE);
        String input = scanner.nextLine().trim().replaceAll(",", "");
        try {
            discount.setMinOrderAmount(Double.parseDouble(input));
        } catch (Exception e) {
            Print.print("Invalid number", Print.RED);
            Print.waitForKey();
            return false;
        }

        Print.printNoEnter("\nmax order amount (0 for no limit | ',' allowed): ", Print.WHITE);
        input = scanner.nextLine().trim().replaceAll(",", "");
        try {
            discount.setMaxOrderAmount(Double.parseDouble(input));
        } catch (Exception e) {
            Print.print("Invalid number", Print.RED);
            Print.waitForKey();
            return false;
        }
        return true;
    }

    private boolean getExtraDiscountInfo(Discount discount) {
        Print.printNoEnter("\nHow many time user can use it? ",Print.lightSKY);
        String input = scanner.nextLine().trim();
        try {
            discount.setMaxUses(Integer.parseInt(input));
        } catch (Exception e) {
            Print.print("Invalid number", Print.RED);
            Print.waitForKey();
            return false;
        }

        Print.printNoEnter("Expire time (format is 'yyyy-mm-dd'. ex: '2000-01-01')? ",Print.WHITE);
        input = scanner.nextLine().trim();
        try {
            discount.setExpiredAt(Timestamp.valueOf(LocalDate.parse(input, dateFormatter).atStartOfDay()));
        } catch (Exception e) {
            Print.print("Invalid date", Print.RED);
            Print.waitForKey();
            return false;
        }

        Print.printNoEnter("\ndescription: ",Print.WHITE);
        input = scanner.nextLine().trim();
        discount.setDescription(input);

        return true;
    }
}