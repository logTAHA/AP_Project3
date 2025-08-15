package ir.ac.kntu.infrastructure.presentation.cli.seller.pages;

import ir.ac.kntu.application.controller.ProductController;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Scanner;

public class ProductPage {
    private Scanner scanner;
    private ProductController prodCon = ProductController.getInstance();
    private ProductDtoUser product;

    public ProductPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run(ProductDtoUser product) {
        this.product = product;
        while (true) {
            clearPage();

            System.out.println("\n");
            displayProductTitleAndDescription(product);
            System.out.println("\n");

            displayCategoryAndStock(product);
            Print.print("submitted at " + product.getCreateDate(), Print.lightSKY);
            Print.print("shop: " + product.getShopName(), Print.GRAY);
            System.out.println("\n");

            printPriceAndTotalPurchased(product);

            if (!product.getCategory().getDetail().isEmpty()) {
                printProductDetailTable(product.getCategory().getDetail());
            }

            printRateAndComments(product.getAverageRate(), product.getRateCount(), product.getComments());
            printOptions();

            String input = scanner.nextLine().trim().toLowerCase();
            if (input.isBlank() || "q".equals(input)) {
                return;
            }

            if (operator(input)) {
                return;
            }
        }
    }

    private void clearPage() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
    }

    private void displayProductTitleAndDescription(ProductDtoUser product) {
        Print.print(product.getName(), Print.BLUE);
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
        } else {
            Print.print(stock + " is available now", Print.GRAY);
        }
    }

    private void printPriceAndTotalPurchased(ProductDtoUser product) {
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        String formattedPrice = decimalFormat.format(product.getPrice());
        Print.print("Total Purchased: " + product.getTotalPurchased(), Print.BLUE);
        Print.print("\nPrice: " + formattedPrice + "\n", Print.GREEN);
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

    private void printRateAndComments(Float averageRate, int rateCount, List<String> comments) {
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
        Print.print("", Print.WHITE);
    }

    private void printOptions() {
        Print.print("1. Change Price", Print.lightPURPLE);
        Print.print("2. Change Quantity", Print.lightPURPLE);
        Print.print("3. Set Out Of Stock", Print.lightPURPLE);
        Print.print("q. Back", Print.RED);
        Print.printNoEnter("select an option: ", Print.GRAY);
    }

    private boolean operator(String input) {
        boolean exit = false;
        switch (input) {
            case "1" -> exit = changePrice();
            case "2" -> exit = changeQuantity();
            case "3" -> exit = setOutOfStock();
            default -> Print.print("Invalid input", Print.RED);
        }
        waitForKey();
        return exit;
    }

    private boolean changePrice() {
        clearPage();
        Print.printNoEnter("Enter new price: ", Print.WHITE);
        String newPrice = scanner.nextLine().trim();
        long price;
        try {
            price = Long.parseLong(newPrice);
        } catch (Exception e) {
            Print.printNoEnter("Invalid price", Print.RED);
            return false;
        }
        if (price < 0) {
            Print.printNoEnter("Price must be positive", Print.RED);
            return false;
        }
        try {
            prodCon.changeProductPrice(product.getId(), price);
            Print.print("Price changed successfully", Print.GREEN);
            return true;
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            return false;
        }
    }

    private boolean changeQuantity() {
        clearPage();
        Print.printNoEnter("Enter new quantity: ", Print.WHITE);
        String newQuantity = scanner.nextLine().trim();
        int quantity;
        try {
            quantity = Integer.parseInt(newQuantity);
        } catch (Exception e) {
            Print.printNoEnter("Invalid number", Print.RED);
            return false;
        }
        if (quantity < 0) {
            Print.printNoEnter("Number must be positive", Print.RED);
            return false;
        }
        try {
            prodCon.changeProductQuantity(product.getId(), quantity);
            Print.print("Quantity changed successfully", Print.GREEN);
            return true;
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            return false;
        }
    }

    private boolean setOutOfStock() {
        try {
            prodCon.changeProductQuantity(product.getId(), 0);
            Print.print("Set out of stock successfully", Print.GREEN);
            return true;
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            return false;
        }
    }
}