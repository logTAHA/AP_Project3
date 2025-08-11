package ir.ac.kntu.infrastructure.presentation.cli.moderator;

import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorActivitySeller;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorActivityUser;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorCheckUsersPage;
import ir.ac.kntu.infrastructure.presentation.cli.moderator.pages.ModeratorOrderPage;

import java.util.Scanner;

public class ModeratorMainPage {
    private Scanner scanner;

    private ModeratorCheckUsersPage moderatorUsers;
    private ModeratorOrderPage moderatorOrder;
    private ModeratorActivitySeller modActivitySeller;
    private ModeratorActivityUser modActivityUser;

    public ModeratorMainPage(Scanner scanner) {
        this.scanner = scanner;
        moderatorUsers = new ModeratorCheckUsersPage(scanner);
        moderatorOrder = new ModeratorOrderPage(scanner);
        modActivitySeller = new ModeratorActivitySeller(scanner);
        modActivityUser = new ModeratorActivityUser(scanner);
    }

    public void run() {
        while (true) {
            Print.clear();

            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            optionOperator(input);
        }
    }

    private void optionOperator(String input) {
        switch (input) {
            case "a" -> moderatorUsers.run();
            case "b" -> moderatorOrder.run();
            case "c" -> modActivitySeller.run();
            case "d" -> modActivityUser.run();
            default -> {
                Print.print("Invalid option: ", Print.RED);
                Print.waitForKey();
            }
        }
    }

    private void printOptions() {
        Print.print("a. users", Print.lightPURPLE);
        Print.print("b. orders", Print.lightPURPLE);
        Print.print("c. sellers activity", Print.lightPURPLE);
        Print.print("d. users activity", Print.lightPURPLE);
        Print.print("q. quit", Print.RED);

        Print.printNoEnter("\nEnter your options: ", Print.GRAY);
    }
}
