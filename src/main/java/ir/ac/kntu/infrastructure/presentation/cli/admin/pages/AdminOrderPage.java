package ir.ac.kntu.infrastructure.presentation.cli.admin.pages;

import ir.ac.kntu.application.controller.OrderController;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.OrderHistory;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AdminOrderPage {
    private List<Order> orders;
    private OrderController orderCon = OrderController.getInstance();
    private Scanner scanner;

    public AdminOrderPage(Scanner scanner) {
        this.scanner = scanner;
    }

    private LocalDate startTimeFilter = null;
    private LocalDate endTimeFilter = null;
    private String buyerEmailFilter = null;

    public void run() {
        resetFilter();
        while (true) {
            clear();

            if (!updateOrders()) {
                break;
            }
            sortAndFilterOrders();

            if (orders.isEmpty()) {
                Print.print("No orders found", Print.YELLOW);
            }
            printOrdersAndOptions();

            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }

            if (optionOperator(input)) {
                continue;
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
            orders = orderCon.getAllOrders();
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

    private void sortAndFilterOrders() {
        List<Order> toDelete = orders.stream().
                filter(order ->
                        (startTimeFilter != null && order.getCreatedAt().toLocalDateTime().toLocalDate().isBefore(startTimeFilter)) ||
                        (endTimeFilter != null && order.getCreatedAt().toLocalDateTime().toLocalDate().isAfter(endTimeFilter)) ||
                        (buyerEmailFilter != null && (order.getBuyerEmail() == null || !order.getBuyerEmail().equalsIgnoreCase(buyerEmailFilter)))
                ).toList();
        orders.removeAll(toDelete);

        Comparator<Order> comp = Comparator.comparing(Order::getCreatedAt, Comparator.reverseOrder());
        orders.sort(comp);
    }

    private void printOrdersAndOptions() {
        for (Order order : orders) {
            Print.print("-----order id: " + order.getId() + "----------------", Print.GRAY);
            DecimalFormat formatter = new DecimalFormat("#,###");
            String formatted = formatter.format(order.getTotalPrice() + order.getSendPrice() - order.getDiscountAmount());
            Print.print("buyer: " + order.getBuyerEmail(), Print.WHITE);
            Print.print("price: " + formatted, Print.WHITE);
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
        }
        Print.print("\n-------------------------------------------\n", Print.GRAY);
        filterPrintStatus();
        Print.print("select an order to see detail", Print.WHITE);
        Print.print("a. Filter", Print.WHITE);
        Print.print("b. Reset Filter", Print.WHITE);
        Print.print("q. to go back\n", Print.RED);
        Print.printNoEnter("Select an option: ", Print.GRAY);
    }

    private void filterPrintStatus() {
        if (startTimeFilter != null || endTimeFilter != null || buyerEmailFilter != null) {
            Print.printNoEnter("Orders", Print.BLUE);
            if (startTimeFilter != null) {
                Print.printNoEnter(" after " + startTimeFilter, Print.lightPURPLE);
            }
            if (startTimeFilter != null && endTimeFilter != null) {
                Print.printNoEnter(" and", Print.lightPURPLE);
            }
            if (endTimeFilter != null) {
                Print.printNoEnter(" before " + endTimeFilter, Print.lightPURPLE);
            }
            if (buyerEmailFilter != null) {
                Print.printNoEnter(" with buyer email '" + buyerEmailFilter + "'", Print.lightSKY);
            }
            System.out.print("\n");
        }
    }

    private boolean optionOperator(String input) {
        if ("a".equals(input)) {
            filter();
            return true;
        } else if ("b".equals(input)) {
            resetFilter();
            return true;
        } else {
            return false;
        }
    }

    private void filter() {
        clear();
        resetFilter();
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
                resetFilter();
                waitForKey();
                return;
            }
        }
        filterHelper();
    }

    private void filterHelper() {
        Print.printNoEnter("Enter buyer email or leave empty to skip: ", Print.WHITE);
        String buyerEmail = scanner.nextLine().trim();
        if (!buyerEmail.isBlank()) {
            buyerEmailFilter = buyerEmail;
        }
    }

    private void resetFilter() {
        startTimeFilter = null;
        endTimeFilter = null;
        buyerEmailFilter = null;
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
        Print.print("Order ID: " + order.getId() + "\n", Print.lightSKY);
        Print.print("Buyer ID: " + order.getUserId(), Print.WHITE);
        Print.print("Buyer Email: " + order.getBuyerEmail() + "\n", Print.WHITE);
        Print.print("Factor\n", Print.WHITE);
        Print.print("    products:", Print.GRAY);
        printProductsInOrder(order.getProducts());
        Print.print("History:", Print.GRAY);
        printOrderHistory(order.getHistories());

        // print other data
        printOrderFinancials(order);
        printOrderMeta(order);
    }

    private void printOrderFinancials(Order order) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formatTotalPrice = formatter.format(order.getTotalPrice());
        String formatSendPrice = formatter.format(order.getSendPrice());
        String formatFinalPrice = formatter.format(order.getTotalPrice() + order.getSendPrice() - order.getDiscountAmount());

        Print.print("---------------------------------------------------------------", Print.GRAY);
        Print.print("\tTotal Price: " + formatTotalPrice, Print.CYAN);
        Print.print("\tSend Price: " + formatSendPrice, Print.CYAN);

        Print.printNoEnter("\tDiscount: " + formatter.format(order.getDiscountAmount()), Print.CYAN);
        if ("percentage".equals(order.getDiscount().getDiscountType())) {
            Print.printNoEnter(" (" + order.getDiscount().getDiscountValue() + "%)", Print.GRAY);
        }
        System.out.println();

        Print.print("Final Price: " + formatFinalPrice + "\n\n", Print.GREEN);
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

        Print.print("Address:", Print.BLUE);
        printAddress(order.getAddress());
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
            String formatFinalPrice = formatter.format((long) product.getPrice() * count);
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

            printRateAndSettle(product,color);

            System.out.print("\n                ");
            Print.printNoEnter("product id: " + product.getId() + " | " + "Shop: " + product.getShopName() + " | serial: " + product.getShopSerial(),Print.GRAY);
            System.out.print("\n");
            temp++;
        }
    }

    private void printRateAndSettle(Product product, String color) {
        if (product.getUserRate() == null || product.getUserRate() == 0) {
            Print.printNoEnter(" | Not Rated ", Print.YELLOW);
        } else {
            Print.printNoEnter(" | Rate " + product.getUserRate() + " / 5", color);
        }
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

    private void printOrderHistory(List<OrderHistory> orderHistory) {
        if (orders == null || orders.isEmpty()) {
            Print.print("No orders found", Print.YELLOW);
            return;
        }
        Comparator<OrderHistory> comp = Comparator.comparing(OrderHistory::getChangedAt, Comparator.reverseOrder());
        orderHistory.sort(comp);
        for (OrderHistory h : orderHistory) {
            Print.print("        --------------------------------------", Print.GRAY);
            Print.print("        Status: " + h.getStatus(), Print.WHITE);
            Print.print("        Time: " + h.getChangedAt(), Print.lightSKY);
            Print.print("        Note: " + h.getNote(), Print.WHITE);
        }
    }

    private void printAddress(Address address) {
        if (address == null) {
            Print.print("No address found", Print.YELLOW);
            return;
        }
        Print.print("    Province: " + address.getProvince().getName(), Print.WHITE);
        Print.print("    Postal Code: " + address.getPostalCode(), Print.WHITE);
        Print.print("    Exact Address: " + address.getExactAddress(), Print.GRAY);
        Print.print("    Extra Info: " + address.getExtraInfo(), Print.GRAY);
    }

    private Integer parsInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid input, just enter a number", Print.RED);
            waitForKey();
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