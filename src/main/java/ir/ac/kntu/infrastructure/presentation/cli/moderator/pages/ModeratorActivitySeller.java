package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.text.DecimalFormat;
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

    public void run() {
        while (true) {
            Print.clear();

            if (!updateSellers(month)) {
                return;
            }

            printSellers();


            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }

            optionOperator(input);
        }
    }

    private void optionOperator(String input) {
        if ("s".equals(input)) {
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

    private void sellerFullPage(User user, List<Product> products) {
        Print.clear();

        System.out.println(products.size());

        Print.waitForKey();
    }

    private void sortPage() {

    }

    private void printOptions() {
        Print.print("select seller by id, shop name or serial", Print.WHITE);
        Print.print("s. sort by", Print.WHITE);
        Print.print("q. back", Print.RED);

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
}
