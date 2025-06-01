package ir.ac.kntu.infrastructure.presentation.cli;

import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.List;

public class Print {
    public static final String RESET = "\u001B[0m";

    public static final String GREEN = "\u001B[38;2;144;238;144m";
    public static final String YELLOW = "\u001B[93m";
    public static final String RED = "\u001B[38;2;255;120;120m";
    public static final String BLUE = "\u001B[38;5;45m";
    public static final String MAGENTA = "\u001B[95m";
    public static final String CYAN = "\u001B[96m";
    public static final String WHITE = "\u001B[97m";
    public static final String GRAY = "\u001B[38;2;140;140;140m";

    public static final String lightPURPLE = "\u001B[38;2;200;160;255m";
    public static final String lightSKY = "\u001B[38;2;150;220;255m";


    public static void print(String text, String colorCode) {
        System.out.println(colorCode + text + RESET);
    }

    public static void printNoEnter(String text, String colorCode) {
        System.out.print(colorCode + text + RESET);
    }

    public static void clear() throws IOException, InterruptedException {
        new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        Print.print("-----------------------------Taha Shop-----------------------------", Print.BLUE);
        Print.print("-------------------------------------------------------------------", Print.BLUE);
    }

    public static void waitForKey() throws IOException, InterruptedException {
        new ProcessBuilder("cmd", "/c", "pause").inheritIO().start().waitFor();
    }

    // User part
    public static void clearUserHeader(String username, double balance, String role) throws IOException, InterruptedException {
        new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        Print.print("-----------------------------Taha Shop-----------------------------", Print.BLUE);
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formatedBalance = formatter.format(balance);
        Print.printNoEnter("--", Print.BLUE);
        Print.printNoEnter(role + ": " + username, Print.lightPURPLE);
        for (int i = 0; i < 67 - (2 + 2 + role.length() + username.length() + 9 + formatedBalance.length() + 2); i++) {
            Print.printNoEnter("-", Print.BLUE);
        }

        Print.printNoEnter("balance: " + formatedBalance, Print.lightPURPLE);
        Print.printNoEnter("--\n", Print.BLUE);
    }

    public static void printProductCard(int prodId, ProductDtoUser prd) {
        if (prd.getName() == null) {
            prd.setName("Name not entered");
        }
        if (prd.getDescription() == null) {
            prd.setDescription("Description not entered");
        }
        if (prd.getCategory() == null) {
            prd.getCategory().setName("Category not entered");
        }

        prd.setDescription(prd.getDescription().replaceAll("\\s", " "));
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formatedPrice = formatter.format(prd.getPrice());

        printHeader(prodId, prd.getShopName());
        printNameLine(prd.getName());
        printEmptyLine();
        printDescriptionLine(prd.getDescription());
        printCategoryPriceLine(prd.getCategory().getName(), formatedPrice);
        printFooter(prd.getStock());
    }

    private static void printHeader(int prodId, String shop) {
        Print.printNoEnter("  +--", Print.WHITE);
        String headerId = "select: \"" + prodId + "\"";
        String headerUsername = "shop: " + shop;
        Print.printNoEnter(headerId, Print.GRAY);
        int dashCount = 61 - (2 + headerId.length() + headerUsername.length() + 2);
        for (int i = 0; i < dashCount; i++) {
            Print.printNoEnter("-", Print.WHITE);
        }
        Print.printNoEnter(headerUsername, Print.GRAY);
        Print.print("--+", Print.WHITE);
    }

    private static void printNameLine(String name) {
        if (name.length() > 30) {
            name = name.substring(0, 27) + "...";
        }
        Print.printNoEnter("  |", Print.WHITE);
        float space = (61 - name.length()) / 2.0f;
        int left = (int) Math.floor(space);
        int right = (int) Math.ceil(space);
        for (int i = 0; i < left; i++) {
            System.out.print(" ");
        }
        Print.printNoEnter(name, Print.CYAN);
        for (int i = 0; i < right; i++) {
            System.out.print(" ");
        }
        Print.print("|", Print.WHITE);
    }

    private static void printEmptyLine() {
        Print.printNoEnter("  |  ", Print.WHITE);
        Print.print("                                                           |", Print.WHITE);
    }

    private static void printDescriptionLine(String description) {
        if (description.length() > 57) {
            description = description.substring(0, 54) + "...";
        }
        Print.printNoEnter("  |  ", Print.WHITE);
        Print.printNoEnter(description, Print.GRAY);
        int spaces = 61 - (2 + description.length());
        for (int i = 0; i < spaces; i++) {
            System.out.print(" ");
        }
        Print.print("|", Print.WHITE);
    }

    private static void printCategoryPriceLine(String category, String formatedPrice) {
        if (category.length() > 24) {
            category = category.substring(0, 21) + "...";
        }
        Print.printNoEnter("  |  ", Print.WHITE);
        Print.printNoEnter("Category: ", Print.GRAY);
        Print.printNoEnter(category, Print.WHITE);
        int spaces = 61 - (12 + category.length() + formatedPrice.length() + 7 + 2);
        for (int i = 0; i < spaces; i++) {
            System.out.print(" ");
        }
        Print.printNoEnter("Price: ", Print.GRAY);
        Print.printNoEnter(formatedPrice, Print.WHITE);
        Print.print("  |", Print.WHITE);
    }

    private static void printFooter(int stock) {
        if (stock == 0) {
            Print.printNoEnter("  +--", Print.WHITE);
            Print.printNoEnter("Out of stock", Print.RED);
            Print.print("-----------------------------------------------+", Print.WHITE);
        } else if (stock < 4) {
            Print.printNoEnter("  +--", Print.WHITE);
            Print.printNoEnter("only ", Print.WHITE);
            Print.printNoEnter(stock + "", Print.RED);
            Print.printNoEnter(" remaining", Print.WHITE);
            Print.print("-------------------------------------------+", Print.WHITE);
        } else {
            Print.print("  +-------------------------------------------------------------+", Print.WHITE);
        }
    }

    public static void printRequests(List<Request> requests) {
        for (Request request : requests) {
            Print.print("\n------------------------------------------------", Print.GRAY);
            Print.print("Request ID: " + request.getId(), Print.WHITE);
            Print.print("Request Type: " + request.getType(), Print.WHITE);
            String statusColor = switch (request.getStatus()) {
                case "pending" -> Print.YELLOW;
                case "accepted" -> Print.GREEN;
                default -> Print.RED;
            };
            Print.print("\nRequest Status: " + request.getStatus() + "\n", statusColor);
            Print.print("Request Message:\n" + request.getMessage(), Print.GRAY);
            if (request.getResponse() != null) {
                Print.print("Request Response:\n" + request.getResponse(), Print.WHITE);
            }
            Print.print("Create Time: " + request.getCreateTime(), Print.GRAY);
            if (request.getResponseTime() != null) {
                Print.print("Response Time: " + request.getResponseTime(), Print.GRAY);
            }
        }
    }
}