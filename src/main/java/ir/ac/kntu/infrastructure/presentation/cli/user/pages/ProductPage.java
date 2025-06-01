package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.ProductController;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import org.json.JSONObject;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Scanner;

public class ProductPage {
    private Scanner scanner;

    public ProductPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run(UserDtoUser user, ProductDtoUser product) {
        try {
            Print.clearUserHeader(user.getUsername(), user.getBalance(), user.getRole());
        } catch (IOException | InterruptedException e) {/**/}
        System.out.println("\n");
        Print.print(product.getName(), Print.BLUE);
        System.out.println("\n");
        Print.print("Description: ", Print.GRAY);
        Print.print(product.getDescription(), Print.WHITE);
        System.out.println("\n");
        Print.printNoEnter("category: ", Print.GRAY);
        Print.printNoEnter(product.getCategory().getName(), Print.WHITE);
        Print.print("(id:" + product.getCategory().getId() + ")", Print.GREEN);
        int stock = product.getStock();
        if (stock == 0) {
            Print.print("OUT OF STOCK", Print.RED);
        } else if (stock < 4) {
            Print.printNoEnter("only ", Print.YELLOW);
            Print.printNoEnter(stock + " ", Print.RED);
            Print.print("remaining", Print.YELLOW);
        } else if (stock > 20) {
            Print.print("More than 20 is available now", Print.GREEN);
        } else Print.print(stock + " is available now", Print.GRAY);
        Print.print("submitted at " + product.getCreateDate(), Print.lightSKY);
        Print.print("shop: " + product.getShopName(), Print.GRAY);
        System.out.println("\n");
        DecimalFormat df = new DecimalFormat("#,###");
        String formatedPrice = df.format(product.getPrice());
        Print.print(formatedPrice, Print.GREEN);

        if (!product.getCategory().getDetail().isEmpty()) printProductDetailTable(product.getCategory().getDetail());

        printRate(product.getAverageRate(), product.getRateCount());

        int count = product.getCountInUserCart();

        printOptions(count, product.isOutOfStock());

        Print.printNoEnter("select an option: ", Print.GRAY);
        String input = scanner.nextLine().trim().toLowerCase();
        if (input.isBlank()) return;

        operator(input, count > 0, count, product.getId(), product.isOutOfStock());
        try {Print.waitForKey();} catch (Exception ignored) {}
    }

    private void printProductDetailTable(JSONObject detail) {
        int maxColumn1 = 0;
        int maxColumn2 = 0;
        for (String key : detail.keySet()) {
            if (key.length() > maxColumn1) maxColumn1 = key.length();
            int temp = detail.get(key).toString().length();
            if (temp > maxColumn2) maxColumn2 = temp;
        }
        maxColumn1 += 2;
        maxColumn2 += 2;

        // line1
        Print.printNoEnter("+", Print.WHITE);
        int maximum = Math.max(maxColumn1 + maxColumn2, " Details ".length()) + 1;// because in rows we add "|" between a key and val
        for (int i = 0; i < maximum; i++) Print.printNoEnter("-", Print.WHITE);
        Print.print("+", Print.WHITE);
        // Main text
        Print.printNoEnter("|", Print.WHITE);
        for (int i = 0; i < Math.floor((maximum - 7) / 2.0); i++)
            System.out.print(" "); // -7 because "Details".length()
        Print.printNoEnter("Details", Print.GREEN);
        for (int i = 0; i < Math.ceil((maximum - 7) / 2.0); i++) System.out.print(" "); // -7 because "Details".length()
        Print.print("|", Print.WHITE);
        // line2
        printBottomTable(maxColumn1, maximum);

        int count = 0; //for different color each line
        for (String key : detail.keySet()) {
            String value = detail.get(key).toString();
            String color;
            if (count % 2 == 0) color = Print.lightSKY;
            else color = Print.lightPURPLE;

            Print.printNoEnter("| ", Print.WHITE);
            Print.printNoEnter(key, color);
            for (int i = 0; i < maxColumn1 - key.length() - 1; i++) System.out.print(" ");
            Print.printNoEnter("| ", Print.WHITE);
            Print.printNoEnter(value, color);
            for (int i = 0; i < maxColumn2 - value.length() - 1; i++) System.out.print(" ");
            Print.print("|", Print.WHITE);
            // bottom
            printBottomTable(maxColumn1, maximum);
            count++;
        }
    }

    private void printBottomTable(int maxColumn1, int maximum) {
        Print.printNoEnter("+", Print.WHITE);
        for (int i = 0; i < maxColumn1; i++) Print.printNoEnter("-", Print.WHITE);
        Print.printNoEnter("+", Print.WHITE);
        for (int i = 0; i < maximum - maxColumn1 - 1; i++) Print.printNoEnter("-", Print.WHITE);
        Print.print("+", Print.WHITE);
    }

    private void printRate(Float averageRate, int rateCount) {
        System.out.print("\n");
        if (averageRate == null || rateCount == 0) {
            Print.print("No rate yet", Print.YELLOW);
        } else {
            String formatedAverageRate = String.format("%.1f", averageRate);
            String rateColor;
            if (averageRate < 0) return;
            else if (averageRate < 2) rateColor = Print.RED;
            else if (averageRate < 3.5) rateColor = Print.YELLOW;
            else if (averageRate < 4.5) rateColor = Print.GREEN;
            else rateColor = Print.BLUE;

            Print.printNoEnter("Rate: ", Print.GRAY);
            Print.printNoEnter(formatedAverageRate, rateColor);
            Print.printNoEnter(" / 5 ", Print.WHITE);
            Print.print("(" + rateCount + " people rated)", Print.GRAY);
        }
    }

    private void printOptions(int count, boolean outOfStock) {
        if (outOfStock) {
        } else if (count == 0) {
            Print.print("\na. add to card or enter to exit", Print.WHITE);
        } else {
            Print.print("\nIt's Already in your cart, count: " + count, Print.GREEN);
            Print.print("Enter + or - with a number to increase or decrease the count", Print.WHITE);
            Print.print("or enter 'd' to delete from your cart", Print.YELLOW);
        }
    }

    private void operator(String input, boolean existsInCart, int count, int productId, boolean outOfStock) {
        ProductController prodCon = ProductController.getInstance();
        if (outOfStock) {
            Print.print("Invalid input", Print.RED);
            return;
        }
        if (!existsInCart) {
            if (input.equals("a")) {
                try {
                    prodCon.addToUserCart(productId);
                } catch (Exception e) {
                    Print.print("Error: " + e.getMessage(), Print.RED);
                    return;
                }
                Print.print("Added to cart successfully", Print.GREEN);
            } else Print.print("Invalid input", Print.RED);
            return;
        }
        int entry;
        if (input.equals("d")) {
            try {
                prodCon.deleteFromUserCart(productId);
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
                return;
            }
            Print.print("Deleted from cart", Print.GREEN);
            return;
        }
        if (input.matches("\\+[0-9]+")) {
            try {
                entry = Integer.parseInt(input.substring(1));
            } catch (NumberFormatException e) {
                Print.print("Your entry is so big", Print.RED);
                return;
            }
            if (entry < 0) {
                Print.print("Invalid input", Print.RED);
                return;
            }
            try {
                prodCon.changeProductCountInUserCart(productId, count + entry);
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
                return;
            }
            Print.print("Added to cart successfully", Print.GREEN);
        } else if (input.matches("-[0-9]+")) {
            try {
                entry = Integer.parseInt(input.substring(1));
            } catch (NumberFormatException e) {
                Print.print("Your entry is so big", Print.RED);
                return;
            }
            if (entry < 0) {
                Print.print("Invalid input", Print.RED);
                return;
            }
            if (count - entry < 0)
                Print.print("Decrease more than your count, this product will delete from your cart", Print.YELLOW);

            try {
                prodCon.changeProductCountInUserCart(productId, Math.max(0, count - entry));
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
                return;
            }
            Print.print("Deleted from cart successfully", Print.GREEN);
        } else Print.print("Invalid input", Print.RED);
    }
}
