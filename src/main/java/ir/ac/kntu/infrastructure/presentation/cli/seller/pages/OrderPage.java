package ir.ac.kntu.infrastructure.presentation.cli.seller.pages;

import ir.ac.kntu.application.controller.OrderController;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class OrderPage {
    private List<Order> orders;
    private OrderController orderCon = OrderController.getInstance();
    private Scanner scanner;

    public OrderPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            clear();

            if (!updateOrders()) {
                break;
            }
            sortOrders();
            if (orders.isEmpty()) {
                Print.print("No orders found", Print.YELLOW);
            }
            printOrdersAndOptions();

            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }

            if ("a".equals(input)) {
                settle();
                return;
            }

            Integer choice = parsInt(input);

            if (choice == null) {
                continue;
            }

            if (!isOrderExistById(choice)) {
                Print.print("Id not exist", Print.RED);
                continue;
            }
            showOrderDetail(choice);
        }
        waitForKey();
    }

    private boolean updateOrders() {
        try {
            orders = orderCon.getOrdersSeller();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            return false;
        }
        if (orders == null) {
            Print.print("Error to connecting server", Print.RED);
            return false;
        }
        return true;
    }

    private void sortOrders() {
        Comparator<Order> comp = Comparator.comparing(Order::getCreatedAt, Comparator.reverseOrder());
        orders.sort(comp);
    }

    private void printOrdersAndOptions() {
        for (Order order : orders) {
            Print.print("-----order id: " + order.getId() + "----------------", Print.GRAY);
            Print.print("buyer: " + order.getBuyerEmail(), Print.WHITE);
            Print.print("time: " + order.getCreatedAt(), Print.lightSKY);
            String status = order.getStatus();
            String statusColor = switch (status) {
                case "pending" -> Print.YELLOW;
                case "paid" -> Print.lightSKY;
                case "shipped" -> Print.BLUE;
                case "delivered" -> Print.GREEN;
                default -> Print.RED;
            };
            Print.print("status: " + status, statusColor);

            System.out.print("\n");
        }
        Print.print("\n-------------------------------------------\n", Print.GRAY);
        Print.print("select an order to see detail or complete and pay", Print.WHITE);
        Print.print("a. Request to settle with shop", Print.WHITE);
        Print.print("q. to go back\n", Print.RED);
        Print.printNoEnter("Select an option: ", Print.GRAY);
    }

    private void settle() {
        try {
            orderCon.settleWithSeller();
            Print.print("Request to settle with shop has been sent\nCheck your wallet", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        waitForKey();
    }

    private boolean isOrderExistById(int orderId) {
        return orders.stream().anyMatch(o -> o.getId() == orderId);
    }

    public void showOrderDetail(int orderId) {
        Order order = findOrderById(orderId);
        if (order == null) {
            Print.print("Order not found", Print.RED);
            waitForKey();
            return;
        }
        clear();
        printOrderEverything(order);

        waitForKey();
    }

    private Order findOrderById(int orderId) {
        return orders.stream()
                .filter(o -> o.getId() == orderId)
                .findFirst()
                .orElse(null);
    }

    private void printOrderEverything(Order order) {
        Print.print("Order ID: " + order.getId(), Print.WHITE);
        Print.print("    products:", Print.GRAY);
        printProductsInOrder(order.getProducts());

        // print other data
        printOrderFinancials(order);
        printOrderMeta(order);
    }

    private void printOrderFinancials(Order order) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formatFinalPrice = formatter.format(order.getProducts().entrySet().stream()
                .mapToLong(entry -> entry.getKey().getPrice() * entry.getValue()).sum());

        Print.print("---------------------------------------------------------------", Print.GRAY);
        Print.print("Sum of your products in this order: " + formatFinalPrice + "\n\n", Print.GREEN);
    }

    private void printOrderMeta(Order order) {
        String status = order.getStatus();
        String statusColor = switch (status) {
            case "pending" -> Print.YELLOW;
            case "paid" -> Print.lightSKY;
            case "shipped" -> Print.BLUE;
            case "delivered" -> Print.GREEN;
            default -> Print.RED;
        };
        Print.print("Buyer Email: " + order.getBuyerEmail(), Print.lightPURPLE);
        Print.print("Address:", Print.BLUE);
        printAddress(order.getAddress());
        Print.print("- - - - - - - - - - - - - - - - - - - - - - - -", Print.GRAY);
        Print.print("Status: " + status, statusColor);
        Print.print("Submitted at: " + order.getCreatedAt() + "\n", Print.lightSKY);
    }

    private void printProductsInOrder(Map<Product, Integer> products) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        int maxLenName = 0, maxLenPriceCount = 0, maxLenFinal = 0;
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            Product product = entry.getKey();
            int count = entry.getValue();
            String formattedPrice = formatter.format(product.getPrice()) + " * " + count;
            String formatFinalPrice = formatter.format(product.getPrice() * count);
            maxLenName = Math.max(maxLenName, product.getName().length());
            maxLenPriceCount = Math.max(maxLenPriceCount, formattedPrice.length());
            maxLenFinal = Math.max(maxLenFinal, formatFinalPrice.length());
        }
        helperPrintProduct(products, maxLenName, maxLenPriceCount, maxLenFinal);
    }

    private void helperPrintProduct(Map<Product, Integer> products,int maxLenName, int maxLenPriceCount, int maxLenFinal) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        int temp = 0;
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            Product product = entry.getKey();
            int count = entry.getValue();
            String formatPrice = formatter.format(product.getPrice()) + " * " + count;
            String formatFinalPrice = formatter.format((long) product.getPrice() * count);
            String color = temp % 2 == 0 ? Print.lightPURPLE : Print.lightSKY;
            System.out.print("        ");
            Print.printNoEnter(product.getName(), color);
            helperPrintSpace(maxLenName - product.getName().length());
            Print.printNoEnter(" | ", color);
            Print.printNoEnter(formatPrice, color);
            helperPrintSpace(maxLenPriceCount - formatPrice.length());
            Print.printNoEnter(": ", color);
            Print.printNoEnter(formatFinalPrice, color);
            helperPrintSpace(maxLenFinal - formatFinalPrice.length());

            printSettledStatus(product);

            System.out.print("\n");
            temp++;
        }
    }

    private void printSettledStatus(Product product) {
        if (product.isSettled()) {
            Print.printNoEnter(" | Settled", Print.GREEN);
        } else {
            Print.printNoEnter(" | Not Settled", Print.YELLOW);
        }
    }

    private void helperPrintSpace(int spaceCount) {
        for (int i = 0; i < spaceCount; i++) {
            System.out.print(" ");
        }
    }

    private void printAddress(Address address) {
        if (address == null) {
            Print.print("No address found", Print.YELLOW);
            return;
        }
        Print.print("    Province: " + address.getProvince().getName(), Print.WHITE);
        Print.print("    Postal Code: " + address.getPostalCode(), Print.lightPURPLE);
        Print.print("    Exact Address: " + address.getExactAddress(), Print.WHITE);
        if (!address.getExtraInfo().isBlank()) {
            Print.print("    Extra Info: " + address.getExtraInfo(), Print.GRAY);
        }
        System.out.print("\n");
    }

    private Integer parsInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid input, just enter a number", Print.RED);
            return null;
        }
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