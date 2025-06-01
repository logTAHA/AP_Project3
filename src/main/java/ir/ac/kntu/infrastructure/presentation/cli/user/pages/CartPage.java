package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.OrderController;
import ir.ac.kntu.application.controller.ProductController;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CartPage {
    private int currentPage = 0;
    private int maxPage;
    private int productPerPage = 4;
    private int prodInCurrPage;

    private List<ProductDtoUser> products;
    private ProductController productCon = ProductController.getInstance();
    private OrderController orderCon = OrderController.getInstance();
    private Scanner scanner;

    public CartPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run(UserDtoUser user) {
        ProductPage productPage = new ProductPage(scanner);

        while (true) {
            try {
                Print.clearUserHeader(user.getName(), user.getBalance(), user.getRole());
            } catch (Exception ignored) {}

            if (!updateProducts()) {
                return;
            }

            printProductsInPageAndOther();

            int pageStatus = pageNavigateStatusAndPrint(); // print page navigate icons
            String input = scanner.nextLine().trim().toLowerCase();

            // select Products
            int select = -1;

            try {
                select = Integer.parseInt(input);
            } catch (NumberFormatException e) {/**/}

            if (select >= 1 && select <= prodInCurrPage) {
                productPage.run(user, products.get(currentPage * productPerPage + select - 1));
                continue;
            }
            if ("q".equals(input)) {
                break;
            }
            if ("a".equals(input)) {
                submitOrder();
                return;
            }
            navigateOperator(input, pageStatus); // navigate pages
        }
    }

    private void printPreFactor() {
        int sum = products.stream().mapToInt(p -> p.getPrice() * p.getCountInUserCart()).sum();
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formatedPrice = formatter.format(sum);
        Print.print("\nTotal price: " + formatedPrice + "\n", Print.GREEN);
    }

    public boolean updateProducts() {
        try {
            products = productCon.getProductsInUserCart();
        } catch (Exception e) {
            Print.print("Error: " + e, Print.RED);
            try {
                Print.waitForKey();
            } catch (IOException | InterruptedException ex) {/**/}
            return false;
        }
        if (products == null) {
            products = new ArrayList<>();
        }
        return true;
    }

    private void printProductsInPageAndOther() {
        maxPage = (int) Math.ceil(products.size() / (float) productPerPage);
        if (maxPage != 0) {
            maxPage--;
        }
        prodInCurrPage = Math.min((currentPage + 1) * productPerPage, products.size()) - currentPage * productPerPage;

        if (products.isEmpty()) {
            Print.print("\nNo product found\n", Print.YELLOW);
            return;
        }

        for (int i = currentPage * productPerPage; i < Math.min((currentPage + 1) * productPerPage, products.size()); i++) {
            printProduct(i % productPerPage + 1, products.get(i));
        }
        printPreFactor();
        printOptions();
    }

    private void printProduct(int insteadId, ProductDtoUser product) {
        Print.printProductCard(insteadId, product);
    }

    private void printOptions() {
        Print.print("Select product id to see or:\n", Print.WHITE);
        Print.print("For increase, decrease count or delete a product just enter its id", Print.GRAY);
        Print.print("a. To continue and select address", Print.lightSKY);

        Print.print("q. quit\n", Print.RED);
    }

    private int pageNavigateStatusAndPrint() {
        int status;
        if (maxPage == 0) { // just 1 page
            status = 0;
            Print.print("only one page (1/1)", Print.lightPURPLE);
        } else if (currentPage == 0) { // in first page
            status = 1;
            Print.print("\">\" for navigate pages (" + (currentPage + 1) + "\\" + (maxPage + 1) + ")", Print.lightPURPLE);
        } else if (currentPage == maxPage) { // in last page
            status = 2;
            Print.print("\"<\" for navigate pages (" + (currentPage + 1) + "\\" + (maxPage + 1) + ")", Print.lightPURPLE);
        } else { // between first and last page
            status = 3;
            Print.print("\"<\" or \">\" for navigate pages (" + (currentPage + 1) + "\\" + (maxPage + 1) + ")", Print.lightPURPLE);
        }
        Print.printNoEnter("\nSelect an option: ", Print.GRAY);

        return status;
    }

    private void navigateOperator(String input, int status) {
        switch (input) {
            // navigate pages
            case "<":
                if (status == 1 || status == 0) {
                    Print.print("Invalid input", Print.YELLOW);
                    try {
                        Print.waitForKey();
                    } catch (IOException | InterruptedException e) {/**/}
                    return;
                }
                currentPage--;
                return;
            case ">":
                if (status == 2 || status == 0) {
                    Print.print("Invalid input", Print.YELLOW);
                    try {
                        Print.waitForKey();
                    } catch (IOException | InterruptedException e) {/**/}
                    return;
                }
                currentPage++;
                return;
            default:
                Print.print("Invalid input", Print.RED);
                try {
                    Print.waitForKey();
                } catch (IOException | InterruptedException e) {/**/}
        }
    }

    private void submitOrder() {
        if (products.isEmpty()) {
            Print.print("No product found", Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }

        AddressPage addressPage = new AddressPage(scanner);
        int addressId = addressPage.runSelectAddress();
        if (addressId == -1) {
            Print.print("Select address failed", Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }
        try {
            orderCon.submitOrder(addressId);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
        }
        Print.print("\nOrder submitted", Print.GREEN);
        Print.print("To complete your order, navigate to the orders section", Print.GRAY);
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}
