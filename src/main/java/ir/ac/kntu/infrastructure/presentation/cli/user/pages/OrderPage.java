package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.OrderController;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.OrderHistory;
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
    private DiscountPage discountPage;
    private Scanner scanner;

    public OrderPage(Scanner scanner) {
        this.scanner = scanner;
        discountPage = new DiscountPage(scanner);
    }

    public void run() {
        while (true) {
            Print.clear();

            if (!updateOrders()) {
                break;
            }
            sortOrders();
            if (orders.isEmpty()) {
                Print.print("No orders found", Print.YELLOW);
                break;
            }
            printOrdersAndOptions();

            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            Integer choice = parsInt(input);

            if (choice == null) {
                waitForKey();
                continue;
            }

            if (!isOrderExistById(choice)) {
                Print.print("Id not exist", Print.RED);
                waitForKey();
                continue;
            }
            showOrderDetail(choice);
        }
        waitForKey();
    }

    private boolean updateOrders() {
        try {
            orders = orderCon.getOrders();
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
            DecimalFormat formatter = new DecimalFormat("#,###");
            String formatted = formatter.format(order.getTotalPrice() + order.getSendPrice() - order.getDiscountAmount());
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

            System.out.print("\n");
        }
        Print.print("\n-------------------------------------------\n", Print.GRAY);
        Print.print("select an order to see detail or complete and pay", Print.WHITE);
        Print.print("q. to go back\n", Print.RED);
        Print.printNoEnter("Select an option: ", Print.GRAY);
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

        Print.clear();
        printOrderEverything(order);

        String input = scanner.nextLine().trim().toLowerCase();

        if ("q".equals(input)) {
            return;
        }

        optionOperator(input, order);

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
        Print.print("Factor\n", Print.WHITE);
        Print.print("    products:", Print.GRAY);
        printProductsInOrder(order.getProducts());
        Print.print("    history:", Print.GRAY);
        printOrderHistory(order.getHistories());

        // print other data
        printOrderFinancials(order);
        printOrderMeta(order);
        printOption(order.getStatus());
    }

    private void printOrderFinancials(Order order) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formatTotalPrice = formatter.format(order.getTotalPrice());
        String formatSendPrice = formatter.format(order.getSendPrice());
        String formatFinalPrice = formatter.format(order.getTotalPrice() + order.getSendPrice() - order.getDiscountAmount());

        Print.print("---------------------------------------------------------------", Print.GRAY);
        Print.print("\tTotal Price: " + formatTotalPrice, Print.lightSKY);
        Print.print("\tSend Price: " + formatSendPrice, Print.lightSKY);

        Print.printNoEnter("\tDiscount: " + formatter.format(order.getDiscountAmount()), Print.lightSKY);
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

            printRateStatus(product,color);

            System.out.print("\n");
            temp++;
        }
    }

    private void printRateStatus(Product product, String color) {
        if (product.getUserRate() == null || product.getUserRate() == 0) {
            Print.printNoEnter(" | Not Rated", Print.YELLOW);
        } else {
            Print.printNoEnter(" | You Rate " + product.getUserRate() + " / 5", color);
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
        Print.print("    Name: " + address.getAddressName(), Print.WHITE);
        Print.print("    Province: " + address.getProvince().getName(), Print.WHITE);
        Print.print("    Postal Code: " + address.getPostalCode(), Print.WHITE);
        Print.print("    Exact Address: " + address.getExactAddress(), Print.GRAY);
    }

    private void printOption(String status) {
        System.out.print("\n");
        switch (status) {
            case "pending" -> {
                Print.print("1. Pay", Print.GREEN);
                Print.print("2. Select discount", Print.GREEN);
            }
            case "paid" -> Print.print("1. Delivered", Print.GREEN);
            case "delivered" -> Print.print("1. Rate Products", Print.GREEN);
            default -> Print.print("No options available for this order status", Print.YELLOW);
        }
        Print.print("q. Back", Print.RED);
        Print.printNoEnter("Select an option: ", Print.GRAY);
    }

    private void optionOperator(String input, Order order) {
        int orderId = order.getId();

        if ("1".equals(input)) {
            if ("pending".equals(order.getStatus())) {
                payOrder(orderId);
                return;
            }
            if ("paid".equals(order.getStatus())) {
                orderDelivered(orderId);
                return;
            }
            if ("delivered".equals(order.getStatus())) {
                rateProducts(order.getProducts(), orderId);
                return;
            }
        } else if ("2".equals(input) && "pending".equals(order.getStatus())) {
            int discountId = discountPage.selectDiscount();
            if (discountId < 0) {
                Print.print("No discount selected", Print.YELLOW);
                return;
            }
            try {
                orderCon.setOrderDiscount(orderId, discountId);
                Print.print("Discount applied successfully", Print.GREEN);
            } catch (Exception e) {
                Print.print("Error: " + e.getMessage(), Print.RED);
            }
            return;
        }
        Print.print("Invalid option", Print.RED);
    }

    private void payOrder(int orderId) {
        try {
            orderCon.payOrder(orderId);
            Print.print("Order Paid Successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void orderDelivered(int orderId) {
        try {
            orderCon.updateOrderToDelivered(orderId);
            Print.print("Order Delivered Successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void rateProducts(Map<Product, Integer> products, int orderId) {
        Print.clear();
        if (products == null || products.isEmpty()) {
            Print.print("No products found", Print.YELLOW);
            return;
        }
        Print.print("Rate Products (type q to go back)", Print.WHITE);
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            Product product = entry.getKey();
            Print.print(product.getName(), Print.BLUE);
            if (product.getUserRate() != null && product.getUserRate() > 0) {
                Print.print("You rated this product: " + product.getUserRate() + " / 5", Print.GREEN);
                continue;
            }
            Print.printNoEnter("Enter digit for rate this product (1-5): ", Print.GRAY);
            String input = scanner.nextLine().trim();
            if ("q".equals(input)) {
                return;
            }

            String comment = getComment();

            Integer rate = parsInt(input);
            if (!checkRate(rate)) {
                continue;
            }
            rateProduct(orderId,product.getId(),rate, comment);
        }
    }

    private boolean checkRate(Integer rate) {
        if (rate == null) {
            return false;
        }
        if (rate < 1 || rate > 5) {
            Print.print("Invalid input, just enter a number between 1 and 5", Print.RED);
            return false;
        }
        return true;
    }

    private String getComment() {
        Print.printNoEnter("Comment (you can let it empty): ", Print.GRAY);

        return scanner.nextLine().trim();
    }

    private void rateProduct(int orderId, int productId, int rate, String comment) {
        try {
            orderCon.rateProducts(orderId, productId, rate, comment);
            Print.print("Rated successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private Integer parsInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid input, just enter a number", Print.RED);
            return null;
        }
    }

    private void waitForKey() {
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}