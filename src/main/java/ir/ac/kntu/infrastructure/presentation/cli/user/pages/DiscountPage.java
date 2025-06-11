package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.DiscountController;
import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Scanner;

public class DiscountPage {
    private Scanner scanner;

    public DiscountPage(Scanner scanner) {
        this.scanner = scanner;
    }

    private DiscountController discCon = DiscountController.getInstance();
    private List<Discount> discounts;

    public void run() {
        while (true) {
            clear();
            updateDiscounts();
            Print.print("Discounts:\n", Print.lightSKY);
            printDiscounts();
            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            int discountId = parseInt(input);
            if (discountId < 0) {
                Print.print("Just Enter a number", Print.RED);
                waitForKey();
                continue;
            }
            discountDetail(discountId);
        }
    }

    private void updateDiscounts() {
        try {
            discounts = discCon.getUserDiscounts();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void printDiscounts() {
        if (discounts == null || discounts.isEmpty()) {
            Print.print("No discounts available.", Print.YELLOW);
            return;
        }
        for (Discount discount : discounts) {
            Print.printNoEnter("Discount ID: " + discount.getId(), Print.BLUE);
            if ("percentage".equals(discount.getDiscountType())) {
                Print.printNoEnter(" | " + discount.getDiscountValue() + "%", Print.lightPURPLE);
            } else {
                Print.printNoEnter(" | " + discount.getDiscountValue() + " Toman", Print.lightSKY);
            }
            Print.printNoEnter(" | Code:  " + discount.getCode(), Print.MAGENTA);
            Print.printNoEnter(" | Expiry Date: " + discount.getExpiredAt().toLocalDateTime().toLocalDate()+"\n", Print.YELLOW);
        }
    }

    private void printOptions() {
        Print.print("Select discount id to see", Print.WHITE);
        Print.print("q. Back", Print.RED);
        Print.printNoEnter("Please select an option:", Print.GRAY);
    }

    private int parseInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // Invalid input
        }
    }

    public void discountDetail(int discountId) {
        clear();
        Discount discount = discounts.stream().filter(d -> d.getId() == discountId).findFirst().orElse(null);
        if (discount == null) {
            Print.print("Discount not found.", Print.RED);
            waitForKey();
            return;
        }
        System.out.println(LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault()));
        Print.print("Active: " + (discount.isActive() ? "Yes" : "No") + "\n", discount.isActive() ? Print.GREEN : Print.RED);
        Print.print("Discount ID: " + discount.getId(), Print.WHITE);
        Print.print("Code:  " + discount.getCode(), Print.WHITE);
        if (discount.getDescription() != null && !discount.getDescription().isBlank()) {
            Print.print("Description:  " + discount.getDescription(), Print.GRAY);
        }
        if ("percentage".equals(discount.getDiscountType())) {
            Print.print("Discount: " + discount.getDiscountValue() + "%", Print.BLUE);
        } else {
            Print.print("Discount: " + discount.getDiscountValue() + " Toman", Print.BLUE);
            Print.print("min order amount:  " + discount.getMinOrderAmount(), Print.GRAY);
        }
        Print.print("Max use: " + discount.getMaxUses(), Print.WHITE);
        Print.print("You used: " + discount.getUsedCount(), Print.YELLOW);
        System.out.println();
        Print.print("Created at: " + discount.getCreatedAt().toLocalDateTime().toLocalDate(), Print.WHITE);
        Print.print("Expired at: " + discount.getExpiredAt().toLocalDateTime().toLocalDate(), Print.RED);
        waitForKey();
    }

    private void clear() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
    }

    private void waitForKey() {
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}
