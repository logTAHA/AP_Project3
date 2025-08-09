package ir.ac.kntu.infrastructure.presentation.cli.shared;

import ir.ac.kntu.application.controller.NotificationController;
import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.user.pages.DiscountPage;
import ir.ac.kntu.infrastructure.presentation.cli.user.pages.RequestPage;
import ir.ac.kntu.infrastructure.presentation.cli.user.pages.ShopPage;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class NotificationPage {
    private Scanner scanner;
    private ShopPage shopPage;
    private DiscountPage discountPage;
    private RequestPage requestPage;
    private DateTimeFormatter dateTimeFormatter;

    public NotificationPage(Scanner scanner) {
        this.scanner = scanner;
        shopPage = new ShopPage(scanner);
        discountPage = new DiscountPage(scanner);
        requestPage = new RequestPage(scanner);
        dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm");
    }

    private NotificationController notifCon = NotificationController.getInstance();
    private List<Notification> notifications;

    public void run() {
        while (true) {
            clear();

            if (!updateNotifications()) {
                return;
            }

            printNotificationsList();
            Print.print("\nEnter notification ID to view details", Print.WHITE);
            Print.print("q. to go back", Print.RED);
            Print.printNoEnter("Enter an option: ", Print.GRAY);
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            optionOperator(input);
        }
    }

    private void optionOperator(String input) {
        int notificationId;
        try {
            notificationId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Print.print("Just enter a number", Print.RED);
            waitForKey();
            return;
        }

        Notification notification = notifications.stream().filter(n -> n.getId() == notificationId).findFirst().orElse(null);
        if (notification == null) {
            Print.print("Notification with ID " + notificationId + " not found", Print.RED);
            waitForKey();
            return;
        }
        notificationDetails(notification);
    }

    private void notificationDetails(Notification notification) {
        clear();
        Print.print("Notification ID: " + notification.getId(), Print.WHITE);
        Print.print(notification.getTitle(), Print.BLUE);
        Print.print("\nMessage: " + notification.getMessage() + "\n", Print.GRAY);

        Print.print("Type: " + notification.getType().replace('_', ' '), getTypeColor(notification.getType()));
        Print.print("Created at: " + notification.getCreatedAt().toLocalDateTime().format(dateTimeFormatter) + "\n", Print.GRAY);

        printDetailOption(notification.getType());

        Print.print("q. To go back", Print.RED);
        Print.printNoEnter("Enter an option: ", Print.GRAY);
        String input = scanner.nextLine().trim().toLowerCase();

        if ("q".equals(input)) {
            return;
        }
        if ("a".equals(input)) {
            handleAction(notification);
        } else {
            Print.print("Invalid option", Print.RED);
            waitForKey();
        }
    }

    private void printDetailOption(String type) {
        if ("new_discount".equals(type)) {
            Print.print("a. To see discount detail", Print.WHITE);
        } else if ("product_available".equals(type)) {
            Print.print("a. To see product", Print.WHITE);
        } else if ("review_request".equals(type)) {
            Print.print("a. To see request detail", Print.WHITE);
        }
    }

    private void handleAction(Notification notification) {
        if ("new_discount".equals(notification.getType())) {
            discountPage.discountDetail(notification.getObjectId(), true);
        } else if ("product_available".equals(notification.getType())) {
            shopPage.seeProductById(notification.getObjectId());
        } else if ("review_request".equals(notification.getType())) {
            requestPage.requestDetail(notification.getObjectId(), true);
        } else {
            Print.print("Invalid option", Print.RED);
            waitForKey();
        }
    }

    private void printNotificationsList() {
        if (notifications.isEmpty()) {
            Print.print("No notifications found\n", Print.YELLOW);
            return;
        }

        for (Notification notification : notifications) {
            Print.print("--ID: " + notification.getId() + "-----------------------------------------", Print.GRAY);
            Print.print("  " + notification.getTitle(), Print.BLUE);
            Print.print("  " + notification.getType().replace('_',' '), getTypeColor(notification.getType()));
            Print.print("  " + notification.getCreatedAt().toLocalDateTime().format(dateTimeFormatter) + "\n", Print.GRAY);
        }
    }

    private String getTypeColor(String type) {
        return switch (type) {
            case "review_request" -> Print.GREEN;
            case "new_discount" -> Print.BLUE;
            case "product_available" -> Print.MAGENTA;
            case "general_message" -> Print.WHITE;
            case "info" -> Print.lightSKY;
            default -> Print.GRAY;
        };
    }

    private boolean updateNotifications() {
        try {
            notifications = notifCon.getUserNotifications();
            return true;
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            waitForKey();
            return false;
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
