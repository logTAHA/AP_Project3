package ir.ac.kntu.infrastructure.presentation.cli;

import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;

import java.text.DecimalFormat;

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

    public static void clear() {
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (Exception ignored) {}

        Print.print("---------------------------------Taha Shop---------------------------------", Print.BLUE);
        Print.print("---------------------------------------------------------------------------", Print.BLUE);
    }

    public static void waitForKey() {
        try {
            new ProcessBuilder("cmd", "/c", "pause").inheritIO().start().waitFor();
        } catch (Exception ignored) {}
    }

    public static void printProductCart(int prodId, ProductDtoUser prd) {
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

    // print user cart
    public static void printUserCart(User user1, User user2) {
        String borderColor1 = getUserRoleColor(user1.getRole());
        String borderColor2 = getUserRoleColor(user2.getRole());

        // print header
        printBorderUserCart(borderColor1, borderColor2);
        printUsernameUserCart(user1.getUsername() + " (" + user1.getUserId() + (user1.isUserBlocked() ? " blocked" : "") + ")",
                    user2.getUsername() + " (" + user2.getUserId() + (user2.isUserBlocked() ? " blocked" : "") + ")",
                              user1.isUserBlocked() ? Print.RED : borderColor1,
                              user2.isUserBlocked() ? Print.RED : borderColor2);
        printBorderUserCart(borderColor1, borderColor2);

        printItemUserCart("name: " + user1.getName(), "name: " + user2.getName(), borderColor1, borderColor2);
        printItemUserCart("email: " + user1.getEmail(), "email: " + user2.getEmail(), borderColor1, borderColor2);
        printItemUserCart("number: " + user1.getNumber(), "number: " + user2.getNumber(), borderColor1, borderColor2);
        printRoleUserCart("role: " + user1.getRole(), "role: " + user2.getRole(), borderColor1, borderColor2);

        printBorderUserCart(borderColor1, borderColor2);
    }

    private static void printRoleUserCart(String role1, String role2, String color1, String color2) {
        Print.printNoEnter("| ", color1);
        Print.printNoEnter(role1, color1);
        for (int i = 0; i < 30 - role1.length(); i++) {
            System.out.print(" ");
        }
        Print.printNoEnter(" |", color1);
        /// ////////////////////////////////////////
        Print.printNoEnter("  |  ", Print.GRAY);
        /// ////////////////////////////////////////
        Print.printNoEnter("| ", color2);
        Print.printNoEnter(role2, color2);
        for (int i = 0; i < 30 - role2.length(); i++) {
            System.out.print(" ");
        }
        Print.print(" |", color2);
    }

    private static void printItemUserCart(String item1, String item2, String color1, String color2) {
        Print.printNoEnter("| ", color1);
        Print.printNoEnter(item1, Print.WHITE);
        for (int i = 0; i < 30 - item1.length(); i++) {
            System.out.print(" ");
        }
        Print.printNoEnter(" |", color1);
        /// ////////////////////////////////////////
        Print.printNoEnter("  |  ", Print.GRAY);
        /// ////////////////////////////////////////
        Print.printNoEnter("| ", color2);
        Print.printNoEnter(item2, Print.WHITE);
        for (int i = 0; i < 30 - item2.length(); i++) {
            System.out.print(" ");
        }
        Print.print(" |", color2);
    }

    private static void printBorderUserCart(String borderColor1, String borderColor2) {
        Print.printNoEnter("+--------------------------------+", borderColor1);
        Print.printNoEnter("  |  ", Print.GRAY);
        Print.print("+--------------------------------+", borderColor2);
    }

    private static void printUsernameUserCart(String username1, String username2, String color1, String color2) {
        Print.printNoEnter("|", color1);
        for (int i = 0; i < Math.floor((32 - username1.length()) / 2.0); i++) {
            System.out.print(" ");
        }
        Print.printNoEnter(username1, color1);
        for (int i = 0; i < Math.ceil((32 - username1.length()) / 2.0); i++) {
            System.out.print(" ");
        }
        Print.printNoEnter("|", color1);
        /// ////////////////////////////////////////
        Print.printNoEnter("  |  ", Print.GRAY);
        /// ////////////////////////////////////////
        Print.printNoEnter("|", color2);
        for (int i = 0; i < Math.floor((32 - username2.length()) / 2.0); i++) {
            System.out.print(" ");
        }
        Print.printNoEnter(username2, color2);
        for (int i = 0; i < Math.ceil((32 - username2.length()) / 2.0); i++) {
            System.out.print(" ");
        }
        Print.print("|", color2);
    }

    // print single
    public static void printUserCart(User user) {
        String borderColor = getUserRoleColor(user.getRole());

        // print header
        printBorderUserCart(borderColor);
        printUsernameUserCart(user.getUsername() + " (" + user.getUserId() + (user.isUserBlocked() ? " blocked" : "") + ")"
                , user.isUserBlocked() ? Print.RED : borderColor);
        printBorderUserCart(borderColor);

        printItemUserCart("name: " + user.getName(), borderColor);
        printItemUserCart("email: " + user.getEmail(), borderColor);
        printItemUserCart("number: " + user.getNumber(), borderColor);
        printRoleUserCart("role: " + user.getRole(), borderColor);

        printBorderUserCart(borderColor);
    }

    private static void printRoleUserCart(String role, String color) {
        Print.printNoEnter("| ", color);
        Print.printNoEnter(role, color);
        for (int i = 0; i < 30 - role.length(); i++) {
            System.out.print(" ");
        }
        Print.print(" |", color);
    }

    private static void printItemUserCart(String item, String color) {
        Print.printNoEnter("| ", color);
        Print.printNoEnter(item, Print.WHITE);
        for (int i = 0; i < 30 - item.length(); i++) {
            System.out.print(" ");
        }
        Print.print(" |", color);
    }

    private static void printBorderUserCart(String borderColor) {
        Print.print("+--------------------------------+", borderColor);
    }

    private static void printUsernameUserCart(String username, String color) {
        Print.printNoEnter("|", color);
        for (int i = 0; i < Math.floor((32 - username.length()) / 2.0); i++) {
            System.out.print(" ");
        }
        Print.printNoEnter(username, color);
        for (int i = 0; i < Math.ceil((32 - username.length()) / 2.0); i++) {
            System.out.print(" ");
        }
        Print.print("|", color);
    }

    public static String getUserRoleColor(String role) {
        return switch (role) {
            case "user" -> Print.WHITE;
            case "seller" -> Print.BLUE;
            case "admin" -> Print.GREEN;
            case "moderator" -> Print.lightPURPLE;
            default -> Print.RED;
        };
    }
}