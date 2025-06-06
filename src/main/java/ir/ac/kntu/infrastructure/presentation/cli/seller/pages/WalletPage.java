package ir.ac.kntu.infrastructure.presentation.cli.seller.pages;

import ir.ac.kntu.application.controller.WalletController;
import ir.ac.kntu.domain.model.Transaction;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.export.WalletHtmlExporter;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class WalletPage {
    private List<Transaction> transactions;
    private WalletController walCon = WalletController.getInstance();
    private double balance = 0.0;
    private LocalDate startTimeFilter = null;
    private LocalDate endTimeFilter = null;
    private Scanner scanner;

    public WalletPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        DecimalFormat formatter = new DecimalFormat("#,###.0");

        while (true) {
            clear();
            updateTransactions();
            updateBalance();
            sortAndFilterTransactions();

            Print.print("Balance: " + formatter.format(balance) + "\n\nTransactions:", Print.WHITE);

            printTransactions();

            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            if (optionOperator(input)) {
                continue;
            }

            transactionsOperator(input);
        }
    }

    private boolean optionOperator(String input) {
        switch (input) {
            case "a" -> {
                withdraw();
                waitForKey();
                return true;
            }
            case "f" -> {
                filterTransactions();
                return true;
            }
            case "r" -> {
                resetFilters();
                return true;
            }
            case "s" -> {
                WalletHtmlExporter walletReport = new WalletHtmlExporter();
                walletReport.export(transactions);
                waitForKey();
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void transactionsOperator(String input) {
        int transactionId;
        try {
            transactionId = Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid input", Print.RED);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }

        printTransactionDetails(transactionId);


        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void updateTransactions() {
        try {
            transactions = walCon.getWalletTransactions();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void printTransactions() {
        DecimalFormat formatter = new DecimalFormat("#,###.00");
        for (Transaction transaction : transactions) {
            Print.print("    --Transaction ID: " + transaction.getId() + "----------------------------", Print.GRAY);
            String type = transaction.getType();
            String typeColor = switch (type) {
                case "transfer" -> Print.WHITE;
                case "deposit" -> Print.GREEN;
                default -> Print.RED;
            };
            Print.printNoEnter("    Type: ", Print.GRAY);
            Print.print(type, typeColor);
            Print.print("    Amount: " + formatter.format(transaction.getAmount()), Print.GRAY);
            System.out.print("\n");
        }
    }

    private void updateBalance() {
        try {
            balance = walCon.getWalletBalance();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void printOptions() {
        Print.print("Enter transaction ID to view details", Print.WHITE);
        Print.print("a. to withdraw", Print.lightSKY);
        Print.print("f. to Filter", Print.lightSKY);
        Print.print("r. to Reset", Print.lightSKY);
        Print.print("s. to see html report", Print.lightSKY);
        Print.print("q. to go back\n", Print.RED);
        Print.printNoEnter("Enter an option: ", Print.GRAY);
    }

    private void printTransactionDetails(int transactionId) {
        Transaction transaction = transactions.stream()
                .filter(t -> t.getId() == transactionId)
                .findFirst()
                .orElse(null);
        if (transaction == null) {
            Print.print("Transaction not found", Print.RED);
            return;
        }

        clear();
        DecimalFormat formatter = new DecimalFormat("#,###.0000");

        Print.print("Transaction ID: " + transaction.getId(), Print.WHITE);
        Print.print("Type: " + transaction.getType(), Print.BLUE);
        Print.print("Amount: " + formatter.format(transaction.getAmount()), Print.lightSKY);

        if ("transfer".equals(transaction.getType()) || "withdraw".equals(transaction.getType())) {
            Print.print("Sender Wallet ID: " + transaction.getSenderWalletId(), Print.WHITE);
        }
        if ("transfer".equals(transaction.getType()) || "deposit".equals(transaction.getType())) {
            Print.print("Receiver Wallet ID: " + transaction.getReceiverWalletId(), Print.WHITE);
        }
        if ("withdraw".equals(transaction.getType()) || "deposit".equals(transaction.getType())) {
            Print.print("Cart Number: " + transaction.getCartNumber(), Print.WHITE);
        }
        System.out.println();
        Print.print("Note: " + transaction.getNote(), Print.GRAY);
        Print.print("Created At: " + transaction.getCreatedAt(), Print.WHITE);
    }

    private void withdraw() {
        clear();
        Print.printNoEnter("Enter your deposit amount (max 100,000,000): ", Print.WHITE);
        String input = scanner.nextLine().trim();
        double amount;
        try {
            amount = Double.parseDouble(input);
        } catch (Exception ignored) {
            Print.print("Invalid input", Print.RED);
            return;
        }
        if (amount <= 0) {
            Print.print("Invalid amount", Print.RED);
            return;
        }

        Print.printNoEnter("Enter your cart number (16-24 digit): ", Print.WHITE);
        String cartNum = scanner.nextLine().trim();
        if (!cartNum.matches("[0-9]{16,24}")) {
            Print.print("Invalid cart number", Print.RED);
            return;
        }

        try {
            walCon.withdraw(amount, cartNum);
            Print.print("Withdraw successful", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void filterTransactions() {
        clear();
        resetFilters();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        Print.printNoEnter("Enter start date (YYYY-MM-DD) or leave empty to skip: ", Print.WHITE);
        String startInput = scanner.nextLine().trim();
        if (!startInput.isBlank()) {
            try {
                startTimeFilter = LocalDate.parse(startInput, dateFormatter);
            } catch (Exception e) {
                Print.print("Invalid date format, it will be ignored", Print.RED);
            }
        }
        Print.printNoEnter("Enter end date (YYYY-MM-DD) or leave empty to skip: ", Print.WHITE);
        String endInput = scanner.nextLine().trim();
        if (!endInput.isBlank()) {
            try {
                endTimeFilter = LocalDate.parse(endInput, dateFormatter);
            } catch (Exception e) {
                Print.print("Invalid date format, it will be ignored", Print.RED);
            }
        }
        if (startTimeFilter != null && endTimeFilter != null) {
            if (startTimeFilter.isAfter(endTimeFilter)) {
                Print.print("Start date cannot be after end date, filters won't be applied", Print.RED);
                resetFilters();
            } else {
                Print.print("Filters applied: " + startTimeFilter + " to " + endTimeFilter, Print.GREEN);
            }
        }
        waitForKey();
    }

    private void sortAndFilterTransactions() {
        List<Transaction> toDelete = transactions.stream()
                .filter(transaction -> (startTimeFilter != null && transaction.getCreatedAt().toLocalDateTime().toLocalDate().isBefore(startTimeFilter)) ||
                        (endTimeFilter != null && transaction.getCreatedAt().toLocalDateTime().toLocalDate().isAfter(endTimeFilter)))
                .toList();
        transactions.removeAll(toDelete);
        transactions.sort(Comparator.comparing(Transaction::getCreatedAt, Comparator.reverseOrder()));
    }

    private void resetFilters() {
        startTimeFilter = null;
        endTimeFilter = null;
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