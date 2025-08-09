package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ModeratorActivitySeller {
    private Scanner scanner;

    public ModeratorActivitySeller(Scanner scanner) {
        this.scanner = scanner;
        sellers = new LinkedHashMap<>();
        modCon = ModeratorController.getInstance();
        decFormatter = new DecimalFormat("#,###");
    }

    private Map<User, List<Product>> sellers;
    private ModeratorController modCon;
    private int month = 1;
    private DecimalFormat decFormatter;
    private LocalDate start;
    private LocalDate today;

    public void run() {
        while (true) {
            Print.clear();

            if (!updateSellers(month)) {
                return;
            }

            printSellers();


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
        } else if ("s".equalsIgnoreCase(input)) {
            sortPage();
            return;
        }

        User user = sellers.keySet().stream().filter(u -> input.equals(String.valueOf(u.getUserId())) ||
                input.equals(u.getEmail()) || input.equals(u.getNumber()) || input.equals(u.getUsername()) ||
                input.equals(u.getShopName()) || input.equals(u.getShopSerial()) || input.equals(u.getNationalCode())).findFirst().orElse(null);
        if (user == null) {
            Print.print("No user found with this query: '" + input + "'", Print.RED);
            Print.waitForKey();
            return;
        }

        sellerFullPage(user, sellers.get(user));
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

    private void sortPage() {

    }

    private void printOptions() {
        Print.print("\nselect seller by id, shop name or serial", Print.WHITE);

        Print.printNoEnter("a. change month ", Print.WHITE);

        if (month > 0) {
            today = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
            start = today.withDayOfMonth(1).minusMonths(month-1);
            Print.print("(reports: " + month + " month ago till now, " + start + " till " + today + ")", Print.lightSKY);
        } else {
            Print.print("(reports: all time)", Print.BLUE);
        }


        Print.print("s. sort by", Print.WHITE);
        Print.print("q. back\n", Print.RED);

        Print.printNoEnter("Enter your option: ", Print.GRAY);
    }

    private void printSellers() {
        if (sellers == null || sellers.isEmpty()) {
            Print.print("No seller found", Print.YELLOW);
            return;
        }

        for (User user : sellers.keySet()) {
            Print.printNoEnter("  id: " + user.getUserId(), Print.WHITE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.printNoEnter("shop name: " + user.getShopName() + " , serial: " + user.getShopSerial(), Print.lightPURPLE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.print("total sales: " + decFormatter.format(calculateTotalSales(sellers.get(user))), Print.BLUE);
        }
    }

    private long calculateTotalSales(List<Product> products) {
        return products.stream().mapToLong(Product::getSettleAmount).sum();
    }

    private int calculateProdSoldCount(List<Product> products) {
        return products.stream().mapToInt(Product::getOrderedCount).sum();
    }

    private boolean updateSellers(int month) {
        try {
            sellers = modCon.getSellers(month);
            Print.print("Sellers updated", Print.GREEN);
            return true;
        } catch (Exception e) {
            Print.print("Error" + e.getMessage(), Print.RED);
            Print.waitForKey();
            return false;
        }
    }

    /// ///////////////////////////////////////////////////////////////////////////////
    private void sellerFullPage(User user, List<Product> products) {
        Print.clear();
        // seller info
        today = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
        start = today.withDayOfMonth(1).minusMonths(month-1);
        Print.printNoEnter("user id: " + user.getUserId(), Print.WHITE);
        Print.printNoEnter(" | ", Print.GRAY);
        Print.print("national code: " + user.getNationalCode(), Print.WHITE);
        Print.printNoEnter("shop name: " + user.getShopName(), Print.lightSKY);
        Print.printNoEnter(" | ", Print.GRAY);
        Print.print("serial: " + user.getShopSerial(), Print.lightSKY);
        Print.printNoEnter("\ntotal sales: " + decFormatter.format(calculateTotalSales(products)), Print.BLUE);
        if (month > 0) {
            Print.print(" (report is from " + start + " to " + today + ")", Print.lightPURPLE);
        } else {
            Print.print(" (report is from all time)", Print.lightPURPLE);
        }
        Print.print("products sold count: " + calculateProdSoldCount(products), Print.BLUE);

        if (products.isEmpty()) {
            Print.print("\nno products in order exist", Print.YELLOW);
        } else {
            printProductsInOrder(products);
        }
        fullPageOptionOperator(user.getUserId());
    }

    private void printProductsInOrder(List<Product> products) {
        Print.print("\nproducts in orders:", Print.WHITE);
        for (Product product : products) {
            Print.printNoEnter("  id: " + product.getId(), Print.WHITE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.printNoEnter("order id: " + product.getOrderId(), Print.BLUE);
            Print.printNoEnter(" , count: " + product.getOrderedCount(), Print.BLUE);
            Print.printNoEnter(" | ", Print.GRAY);
            Print.printNoEnter("settled: " + (product.isSettled() ? "yes" : "no"), product.isSettled() ? Print.GREEN : Print.RED);
            Print.print(" , amount: " + decFormatter.format(product.getSettleAmount()) + " * " + product.getOrderedCount() +
                    " = " + decFormatter.format(product.getSettleAmount() * product.getOrderedCount()), Print.lightPURPLE);
        }
    }

    private void fullPageOptionOperator(int userId) {
        Print.print("\na. reward seller", Print.WHITE);
        Print.print("q. back", Print.RED);

        Print.printNoEnter("Enter your option: ", Print.GRAY);
        String input = scanner.nextLine().trim().toLowerCase();
        if ("a".equals(input)) {
            rewardSeller(userId);
        }
    }

    private void rewardSeller(int userId) {
        Print.clear();
        Print.printNoEnter("\nenter amount to reward (exp: 100000 or 100,000): ", Print.WHITE);
        String input = scanner.nextLine().trim();
        input = input.replaceAll(",", "");

        long amount;
        try {
            amount = Long.parseLong(input);
        } catch (Exception e) {
            Print.print("Invalid amount", Print.RED);
            Print.waitForKey();
            return;
        }

        Print.printNoEnter("\nare you sure you want to reward " + decFormatter.format(amount) + "? [default n]: ", Print.YELLOW);
        input = scanner.nextLine().trim().toLowerCase();
        if (!"y".equals(input)) {
            Print.print("operation canceled", Print.WHITE);
            Print.waitForKey();
            return;
        }
        Print.printNoEnter("your message to seller for this reward (type \\n for next line): ", Print.WHITE);
        String message = scanner.nextLine().trim().replaceAll("\\\\n", "\n");

        try {
            modCon.rewardSeller(userId, amount, message);
            Print.print("You rewarded seller successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }
}
