package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.SubscribeController;
import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

public class SubscribePage {
    private Scanner scanner;

    public SubscribePage(Scanner scanner) {
        this.scanner = scanner;
    }

    private SubscribeController subCon = SubscribeController.getInstance();
    private UserController userCon = UserController.getInstance();
    private UserDtoUser user;

    public void run() {
        try {
            user = userCon.updateUserStatus();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        if (user.isSubscribed()) {
            runSubscribed();
        } else {
            runUnsubscribed();
        }
    }

    private void runSubscribed() {
        clear();
        Print.print("\nSubscribe plane: PLUS\n",Print.GREEN);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        Print.print("Start: " + formatter.format(user.getSubscribedAt()), Print.WHITE);
        Print.print("Until: " + formatter.format(user.getSubscribedUntil()), Print.WHITE);
        LocalDateTime now = LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault());
        Print.print(ChronoUnit.DAYS.between(now, user.getSubscribedUntil()) + " Days remaining", Print.BLUE);
        waitForKey();
    }

    private void runUnsubscribed() {
        while (true) {
            clear();
            Print.print("\nSubscribe plane: SIMPLE\n",Print.GREEN);
            printPlans();
            String input = scanner.nextLine().trim().toLowerCase();
            switch (input) {
                case "a" -> subscribe(1);
                case "b" -> subscribe(3);
                case "c" -> subscribe(6);
                case "d" -> subscribe(12);
                case "q" -> {
                    return;
                }
                default -> {
                    Print.print("Invalid input", Print.RED);
                    waitForKey();
                    continue;
                }
            }

            waitForKey();
            return;
        }
    }

    private void subscribe(int month) {
        try {
            subCon.subscribe(month);
            Print.print("You subscribed successfully",Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void printPlans() {
        Print.print("a. 1 Month | 110,000", Print.WHITE);
        Print.print("b. 3 Month | 200,000", Print.WHITE);
        Print.print("c. 6 Month | 360,000", Print.WHITE);
        Print.print("d. 1 Year  | 690,000", Print.WHITE);
        Print.print("q. back\n", Print.RED);

        Print.printNoEnter("Enter an option: ", Print.WHITE);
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
