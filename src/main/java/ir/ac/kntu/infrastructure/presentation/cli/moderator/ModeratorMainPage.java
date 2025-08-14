package ir.ac.kntu.infrastructure.presentation.cli.moderator;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorActivitySeller;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorActivityUser;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorCheckUsersPage;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorOrderPage;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ModeratorMainPage {
    private Scanner scanner;

    private ModeratorCheckUsersPage moderatorUsers;
    private ModeratorOrderPage moderatorOrder;
    private ModeratorActivitySeller modActivitySeller;
    private ModeratorActivityUser modActivityUser;
    private ModeratorController modCon;
    private DateTimeFormatter dateFormatter;

    public ModeratorMainPage(Scanner scanner) {
        this.scanner = scanner;
        moderatorUsers = new ModeratorCheckUsersPage(scanner);
        moderatorOrder = new ModeratorOrderPage(scanner);
        modActivitySeller = new ModeratorActivitySeller(scanner);
        modActivityUser = new ModeratorActivityUser(scanner);
        modCon = ModeratorController.getInstance();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    }

    public void run() {
        while (true) {
            Print.clear();

            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            optionOperator(input);
        }
    }

    private void optionOperator(String input) {
        switch (input) {
            case "a" -> moderatorUsers.run();
            case "b" -> moderatorOrder.run();
            case "c" -> modActivitySeller.run();
            case "d" -> modActivityUser.run();
            case "e" -> addGeneralDiscount();
            case "f" -> addGeneralMessage();
            default -> {
                Print.print("Invalid option: ", Print.RED);
                Print.waitForKey();
            }
        }
    }

    private void printOptions() {
        Print.print("a. users", Print.lightPURPLE);
        Print.print("b. orders", Print.lightPURPLE);
        Print.print("c. sellers activity", Print.lightPURPLE);
        Print.print("d. users activity", Print.lightPURPLE);
        Print.print("e. add general discount", Print.lightPURPLE);
        Print.print("f. add general message", Print.lightPURPLE);
        Print.print("q. quit", Print.RED);

        Print.printNoEnter("\nEnter your options: ", Print.GRAY);
    }

    private void addGeneralDiscount() {
        Print.clear();
        Discount discount = getDiscount();

        if (discount == null) {
            return;
        }

        Print.printNoEnter("\nYour message (you can let it empty): ",Print.WHITE);
        String message = scanner.nextLine().trim();

        Print.printNoEnter("\nAre you sure you want to add this general discount? [default n]: ", Print.YELLOW);
        if (!"y".equals(scanner.nextLine().trim())) {
            Print.print("operation canceled", Print.RED);
            Print.waitForKey();
            return;
        }

        try {
            modCon.addGeneralDiscount(discount, message);
            Print.print("\ndiscount send successfully",Print.GREEN);
        } catch (Exception e) {
            Print.print("\nError: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private Discount getDiscount() {
        Discount discount = new Discount();

        Print.printNoEnter("\n1. fixed | 2. percentage | q. back\nSelect discount type: ", Print.BLUE);
        String input = scanner.nextLine().trim();
        switch (input) {
            case "1" -> discount.setDiscountType("fixed");
            case "2" -> discount.setDiscountType("percentage");
            case "q" -> {
                return null;
            }
            default -> {
                Print.print("Invalid option", Print.RED);
                Print.waitForKey();
                return null;
            }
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
        Print.printNoEnter("Expire time (format is 'yyyy-mm-dd'. ex: '2000-01-01')? ",Print.WHITE);
        String input = scanner.nextLine().trim();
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

    // add a general message
    private void addGeneralMessage() {
        Print.clear();

        Notification notif = new Notification();
        Print.print("\nGeneral Message: ", Print.lightSKY);
        Print.printNoEnter("Title: ", Print.WHITE);
        String input = scanner.nextLine().trim();
        notif.setTitle(input);

        Print.printNoEnter("Message: ", Print.WHITE);
        input = scanner.nextLine().trim();
        notif.setMessage(input);

        try {
            modCon.addGeneralMessage(notif);
            Print.print("Message added successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }
}
