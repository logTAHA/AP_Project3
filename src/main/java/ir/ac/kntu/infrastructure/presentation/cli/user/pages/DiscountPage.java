package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.DiscountController;
import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class DiscountPage {
    private Scanner scanner;

    public DiscountPage(Scanner scanner) {
        this.scanner = scanner;
    }

    private DiscountController discCon = DiscountController.getInstance();
    private List<Discount> discounts;
    private DecimalFormat decimalFormat = new DecimalFormat("#,###");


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
            discountDetail(discountId, false);
        }
    }

    private void updateDiscounts() {
        try {
            discounts = discCon.getUserDiscounts();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        // sort
        discounts.sort(Comparator.comparing(Discount::isActive, Comparator.reverseOrder()));
    }

    private void printDiscounts() {
        if (discounts == null || discounts.isEmpty()) {
            Print.print("No discounts available.", Print.YELLOW);
            return;
        }
        for (Discount discount : discounts) {
            Print.printNoEnter("* ", discount.isActive() ? Print.GREEN : Print.RED);
            Print.printNoEnter("Discount ID: " + discount.getId(), Print.BLUE);
            if ("percentage".equals(discount.getDiscountType())) {
                Print.printNoEnter(" | " + discount.getDiscountValue() + "%", Print.lightPURPLE);
            } else {
                Print.printNoEnter(" | " + decimalFormat.format(discount.getDiscountValue()) + " Toman", Print.lightSKY);
            }
            Print.printNoEnter(" | Code:  " + discount.getCode(), Print.MAGENTA);
            Print.printNoEnter(" | Expiry Date: " + discount.getExpiredAt().toLocalDateTime().toLocalDate()+"\n", Print.YELLOW);
        }
    }

    private void printOptions() {
        Print.print("Select discount id to see", Print.WHITE);
        Print.print("q. Back", Print.RED);
        Print.printNoEnter("Please select an option: ", Print.GRAY);
    }

    private int parseInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // Invalid input
        }
    }

    public void discountDetail(int discountId, boolean foreignAccess) {
        clear();

        if (foreignAccess) {
            updateDiscounts();
        }

        Discount discount = discounts.stream().filter(d -> d.getId() == discountId).findFirst().orElse(null);
        if (discount == null) {
            Print.print("Discount not found.", Print.RED);
            waitForKey();
            return;
        }
        Print.print("Active: " + (discount.isActive() ? "Yes" : "No") + "\n", discount.isActive() ? Print.GREEN : Print.RED);
        Print.print("Discount ID: " + discount.getId() + "\nCode: " + discount.getCode(), Print.WHITE);
        if (discount.getDescription() != null && !discount.getDescription().isBlank()) {
            Print.print("Description:  " + discount.getDescription(), Print.GRAY);
        }
        if ("percentage".equals(discount.getDiscountType())) {
            Print.print("Discount: " + discount.getDiscountValue() + "%", Print.BLUE);
        } else {
            Print.print("Discount: " + decimalFormat.format(discount.getDiscountValue()) + " Toman", Print.BLUE);
        }
        printDiscountMinMax(discount.getMinOrderAmount(), discount.getMaxOrderAmount());

        Print.print("Max use: " + discount.getMaxUses() + "\nYou used: " + discount.getUsedCount() + "\n", Print.lightPURPLE);

        printDiscountDates(discount);

        waitForKey();
    }

    private void printDiscountDates(Discount discount) {
        LocalDate now = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());

        Print.print("Created at: " + discount.getCreatedAt().toLocalDateTime().toLocalDate(), Print.WHITE);
        LocalDate expiredAt = discount.getExpiredAt().toLocalDateTime().toLocalDate();
        Print.printNoEnter("Expired at: " + expiredAt, Print.RED);
        Print.print(" (" + Math.max(ChronoUnit.DAYS.between(now,expiredAt), 0) + " day remaining)", Print.GRAY);
    }

    private void printDiscountMinMax(double min, double max) {
        if (min > 0) {
            Print.print("\nMin order amount:  " + decimalFormat.format(min), Print.lightSKY);
            if (max <= 0) {
                System.out.println();
            }
        }
        if (max > 0) {
            if (min <= 0) {
                System.out.println();
            }
            Print.print("Max order amount:  " + decimalFormat.format(max) + "\n", Print.lightSKY);
        }
    }

    private boolean isUserSubscribed() {
        try {
            UserDtoUser user = UserController.getInstance().updateUserStatus();
            return user.isSubscribed();
        } catch (Exception ignored) {
            return false;
        }
    }

    public int selectDiscount() {
        clear();
        updateDiscounts();
        if (discounts == null || discounts.isEmpty()) {
            Print.print("No discounts available", Print.YELLOW);
            waitForKey();
            return -1;
        }
        printDiscounts();
        boolean isUserSubscribed = isUserSubscribed();
        if (isUserSubscribed) {
            Print.printNoEnter("*", Print.GREEN);
            Print.print(" a. 5% subscriptions discount\n", Print.BLUE);
        }

        Print.printNoEnter("Select a discount ID to apply or 'q' to cancel: ", Print.WHITE);
        String input = scanner.nextLine().trim().toLowerCase();
        if ("q".equals(input)) {
            return -1; // Cancel
        }
        if ("a".equals(input) && isUserSubscribed) {
            return 0;
        }

        return handleSelectDiscountInput(input);
    }

    private int handleSelectDiscountInput(String input) {
        int discountId = parseInt(input);
        if (discountId < 0) {
            Print.print("Invalid input", Print.RED);
            waitForKey();
            return -1; // Invalid input
        }
        if (discounts.stream().noneMatch(d -> d.getId() == discountId)) {
            Print.print("Discount not found", Print.RED);
            waitForKey();
            return -1; // Discount not found
        }
        return discountId;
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
