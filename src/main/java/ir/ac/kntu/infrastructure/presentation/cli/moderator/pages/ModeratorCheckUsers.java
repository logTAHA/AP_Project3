package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ModeratorCheckUsers {
    private Scanner scanner;

    public ModeratorCheckUsers(Scanner scanner) {
        this.scanner = scanner;
    }

    private ModeratorController moderatorCon = ModeratorController.getInstance();
    private List<User> users = new ArrayList<>();

    public void run() {
        while (true) {
            Print.clear();

            if (!updateUsers()) {
                return;
            }

            printUsers();

            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
        }
    }

    private void printOptions() {
        Print.print("q. back", Print.RED);
        Print.printNoEnter("\nEnter your options: ", Print.GRAY);
    }

    private boolean updateUsers() {
        try {
            users = moderatorCon.getAllUsers();
            return true;
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            Print.waitForKey();
            return false;
        }
    }

    private void printUsers() {
        for (int i = 0; i < users.size(); i++) {
            if (i < users.size() - 1) {
                Print.printUserCart(users.get(i), users.get(++i));
                System.out.println();
            } else {
                Print.printUserCart(users.get(i));
            }
        }
    }
}
