package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.ProductController;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Scanner;

public class ProductPage {
    private Scanner scanner;

    public ProductPage(Scanner scanner) {
        this.scanner = scanner;
    }

    private ProductController prodCon = ProductController.getInstance();

    public void run(ProductDtoUser product) {
        clear();

        boolean notifSet;
        try {
            notifSet = prodCon.userSetNotifForProduct(product.getId());
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            return;
        }


        displayProductTitleAndDescription(product);

        displayCategoryAndStock(product);
        Print.print("submitted at " + product.getCreateDate(), Print.lightSKY);
        Print.print("shop: " + product.getShopName(), Print.GRAY);
        System.out.println("\n");

        displayPrice(product);

        if (!product.getCategory().getDetail().isEmpty()) {
            printProductDetailTable(product.getCategory().getDetail());
        }

        printRateAndComment(product.getAverageRate(), product.getRateCount(), product.getComments());

        int count = product.getCountInUserCart();
        printOptions(count, product.isOutOfStock(), notifSet);
        String input = scanner.nextLine().trim().toLowerCase();
        if (input.isBlank()) {
            return;
        }

        operator(input, count, notifSet, product);
        waitForKey();
    }

    private void clear() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
    }

    private void displayProductTitleAndDescription(ProductDtoUser product) {
        Print.print("\n" + product.getName(), Print.BLUE);
        System.out.println("\n");
        Print.print("Description: ", Print.GRAY);
        Print.print(product.getDescription(), Print.WHITE);
    }

    private void displayCategoryAndStock(ProductDtoUser product) {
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
        } else {
            Print.print(stock + " is available now", Print.GRAY);
        }
        System.out.println();
    }

    private void displayPrice(ProductDtoUser product) {
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        String formattedPrice = decimalFormat.format(product.getPrice());
        Print.print("Price: " + formattedPrice + "\n", Print.GREEN);
    }

    private void waitForKey() {
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void printProductDetailTable(JSONObject detail) {
        int[] colWidths = calculateColumnWidths(detail);
        int maxColumn1 = colWidths[0], maxColumn2 = colWidths[1];
        int totalWidth = Math.max(maxColumn1 + maxColumn2, " Details ".length()) + 1;

        printTableHeader(maxColumn1, totalWidth);
        printDetailsContent(detail, maxColumn1, maxColumn2, totalWidth);
    }

    private int[] calculateColumnWidths(JSONObject detail) {
        int maxKeyLen = 0, maxValLen = 0;
        for (String key : detail.keySet()) {
            maxKeyLen = Math.max(maxKeyLen, key.length());
            maxValLen = Math.max(maxValLen, detail.get(key).toString().length());
        }
        return new int[]{maxKeyLen + 2, maxValLen + 2};
    }

    private void printTableHeader(int maxColumn1, int totalWidth) {
        Print.printNoEnter("+", Print.WHITE);
        for (int i = 0; i < totalWidth; i++) {
            Print.printNoEnter("-", Print.WHITE);
        }
        Print.print("+", Print.WHITE);

        Print.printNoEnter("|", Print.WHITE);
        printSpace((totalWidth - 7) / 2);
        Print.printNoEnter("Details", Print.GREEN);
        printSpace((int)Math.ceil((totalWidth - 7) / 2.0));
        Print.print("|", Print.WHITE);

        printBottomTable(maxColumn1, totalWidth);
    }

    private void printDetailsContent(JSONObject detail, int maxColumn1, int maxColumn2, int totalWidth) {
        int count = 0;
        for (String key : detail.keySet()) {
            String value = detail.get(key).toString();
            String color = (count++ % 2 == 0) ? Print.lightSKY : Print.lightPURPLE;

            Print.printNoEnter("| ", Print.WHITE);
            Print.printNoEnter(key, color);
            printSpace(maxColumn1 - key.length() - 1);

            Print.printNoEnter("| ", Print.WHITE);
            Print.printNoEnter(value, color);
            printSpace(maxColumn2 - value.length() - 1);

            Print.print("|", Print.WHITE);
            printBottomTable(maxColumn1, totalWidth);
        }
    }

    private void printSpace(int spaceCount) {
        for (int i = 0; i < spaceCount; i++) {
            System.out.print(" ");
        }
    }

    private void printBottomTable(int maxColumn1, int maximum) {
        Print.printNoEnter("+", Print.WHITE);
        for (int i = 0; i < maxColumn1; i++) {
            Print.printNoEnter("-", Print.WHITE);
        }
        Print.printNoEnter("+", Print.WHITE);
        for (int i = 0; i < maximum - maxColumn1 - 1; i++) {
            Print.printNoEnter("-", Print.WHITE);
        }
        Print.print("+", Print.WHITE);
    }

    private String getRateColor(Float averageRate) {
        if (averageRate < 0) {
            return null;
        } else if (averageRate < 2) {
            return Print.RED;
        } else if (averageRate < 3.5) {
            return Print.YELLOW;
        } else if (averageRate < 4.5) {
            return Print.GREEN;
        } else {
            return Print.BLUE;
        }
    }

    private void printRateAndComment(Float averageRate, int rateCount, List<String> comments) {
        System.out.print("\n");
        if (averageRate == null || rateCount == 0) {
            Print.print("No rate yet", Print.YELLOW);
        } else {
            String avgRate = String.format("%.1f", averageRate);
            String rateColor = getRateColor(averageRate);
            if (rateColor == null) {
                return;
            }

            Print.printNoEnter("Rate: ", Print.GRAY);
            Print.printNoEnter(avgRate, rateColor);
            Print.printNoEnter(" / 5 ", Print.WHITE);
            Print.print("(" + rateCount + " people rated)", Print.GRAY);
        }

        printComments(comments);
    }

    private void printComments(List<String> comments) {
        if (comments.isEmpty()) {
            Print.print("No comments yet", Print.YELLOW);
        } else {
            Print.print("\nComments:", Print.lightPURPLE);
            for (String comment : comments) {
                Print.print("  " + comment, Print.WHITE);
                Print.print("  ------------------------------", Print.GRAY);
            }
        }
    }

    private void printOptions(int count, boolean outOfStock, boolean notifSet) {
        if (outOfStock) {
            Print.print("\ncan't add, it's out of stock", Print.YELLOW);
            if (notifSet) {
                Print.print("d. To remove notification alert", Print.YELLOW);
            } else {
                Print.print("a. Notif me when it's available", Print.GREEN);
            }
        } else if (count == 0) {
            Print.print("\na. add to card or enter to exit", Print.WHITE);
        } else {
            Print.print("\nIt's Already in your cart, count: " + count, Print.GREEN);
            Print.print("Enter + or - with a number to increase or decrease the count", Print.WHITE);
            Print.print("or enter 'd' to delete from your cart", Print.YELLOW);
        }
        Print.printNoEnter("select an option: ", Print.GRAY);
    }

    private void operator(String input, int count, boolean notifSet, ProductDtoUser product) {
        boolean existsInCart = count > 0;

        if (product.isOutOfStock()) {
            if ("a".equals(input) && !notifSet) {
                handleNotifMe(product.getId(), notifSet);
                return;
            }

            if ("d".equals(input) && notifSet) {
                handleNotifMe(product.getId(), notifSet);
                return;
            }

            Print.print("Invalid input", Print.RED);
            return;
        }

        if (!existsInCart) {
            handleAddToCart(input, product.getId(), prodCon);
            return;
        }

        if ("d".equals(input)) {
            handleDelete(product.getId());
            return;
        }

        if (input.matches("\\+[0-9]+")) {
            handleIncrement(input, count, product.getId());
        } else if (input.matches("-[0-9]+")) {
            handleDecrement(input, count, product.getId());
        } else {
            Print.print("Invalid input", Print.RED);
        }
    }

    private void handleAddToCart(String input, int productId, ProductController prodCon) {
        if ("a".equals(input)) {
            try {
                prodCon.addToUserCart(productId);
                Print.print("Added to cart successfully", Print.GREEN);
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
            }
        } else {
            Print.print("Invalid input", Print.RED);
        }
    }

    private void handleDelete(int productId) {
        try {
            prodCon.deleteFromUserCart(productId);
            Print.print("Deleted from cart", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void handleIncrement(String input, int count, int productId) {
        int entry;
        try {
            entry = Integer.parseInt(input.substring(1));
            if (entry < 0) {
                Print.print("Invalid input", Print.RED);
                return;
            }
            prodCon.changeProductCountInUserCart(productId, count + entry);
            Print.print("Added to cart successfully", Print.GREEN);
        } catch (NumberFormatException e) {
            Print.print("Your entry is so big", Print.RED);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void handleDecrement(String input, int count, int productId) {
        int entry;
        try {
            entry = Integer.parseInt(input.substring(1));
            if (entry < 0) {
                Print.print("Invalid input", Print.RED);
                return;
            }

            if (count - entry < 0) {
                Print.print("Decrease more than your count, this product will delete from your cart", Print.YELLOW);
            }

            prodCon.changeProductCountInUserCart(productId, Math.max(0, count - entry));
            Print.print("Deleted from cart successfully", Print.GREEN);
        } catch (NumberFormatException e) {
            Print.print("Your entry is so big", Print.RED);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void handleNotifMe(int productId, boolean notifSet) {
        if (notifSet) {
            try {
                prodCon.removeNotifForProduct(productId);
                Print.print("Notification alert removed successfully", Print.GREEN);
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
            }
        } else {
            try {
                prodCon.notifMeWhenProductAvailable(productId);
                Print.print("Notification alert set successfully", Print.GREEN);
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
            }
        }
    }
}