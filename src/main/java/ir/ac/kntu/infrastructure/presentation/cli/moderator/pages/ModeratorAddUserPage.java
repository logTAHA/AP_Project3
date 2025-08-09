package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.RequestType;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ModeratorAddUserPage {
    private Scanner scanner;

    public ModeratorAddUserPage(Scanner scanner) {
        this.scanner = scanner;
    }

    private ModeratorController moderatorCon = ModeratorController.getInstance();

    public void run() {
        while (true) {
            Print.clear();

            System.out.println();

            Print.print("1. add Admin", Print.WHITE);
            Print.print("2. add Moderator", Print.WHITE);
            Print.print("q. back", Print.RED);
            Print.printNoEnter("\nEnter your option: ", Print.GRAY);
            String input = scanner.nextLine().trim().toLowerCase();
            switch (input) {
                case "q" -> {
                    return;
                }
                case "1" -> addAdmin();
                case "2" -> addModerator();
                default -> {
                    Print.print("Invalid option", Print.RED);
                    Print.waitForKey();
                }
            }
        }
    }

    private void addAdmin() {
        Print.clear();

        User user = getBasicInfoForNewUser();
        if (user == null) {
            return;
        }

        Print.printNoEnter("password: ", Print.WHITE);
        String password = scanner.nextLine().trim();

        List<String> limits = getAdminLimitList();
        if (limits == null) {
            return;
        }
        user.setAllowedReqType(new JSONArray(arrayLimitsString(limits)));

        try {
            moderatorCon.createAdmin(user, password);
            Print.print("\nAdmin created successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("\nError: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private String arrayLimitsString(List<String> limitsList) {
        StringBuilder limits = new StringBuilder("[");
        int counter = 0;
        for (String type : limitsList) {
            limits.append("\"").append(type).append("\"");
            if (counter < limitsList.size() - 1) {
                limits.append(", ");
            }
            counter++;
        }

        limits.append("]");
        return limits.toString();
    }

    private List<String> getAdminLimitList() {
        int counter = 0;
        List<String> selectedTypes = new ArrayList<>();
        Print.print("\n--Admin Limits--------------------------------------------", Print.BLUE);
        Print.print("type 'q' at any step to cancel and go back", Print.GRAY);
        for (RequestType type : RequestType.values()) {
            Print.printNoEnter(counter+1 + ": " + type.name() + " | can admin check this request? [default n]: ", counter %2 == 0 ? Print.lightSKY : Print.lightPURPLE);
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return null;
            } else if ("y".equals(input)) {
                selectedTypes.add(type.name());
            }
            counter++;
        }
        return selectedTypes;
    }

    private void addModerator() {
        Print.clear();

        User user = getBasicInfoForNewUser();
        if (user == null) {
            return;
        }

        Print.printNoEnter("password: ", Print.WHITE);
        String password = scanner.nextLine().trim();

        try {
            moderatorCon.createModerator(user, password);
            Print.print("\nAdmin created successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("\nError: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private User getBasicInfoForNewUser() {
        User user = new User();

        Print.print("\ntype q at any step to cancel and go back\n", Print.GRAY);

        Print.printNoEnter("\ntype q at any step to cancel and go back\n  name: ", Print.WHITE);
        String input = scanner.nextLine().trim();
        if ("q".equals(input)) {
            return null;
        }
        user.setName(input);

        Print.printNoEnter("  username: ", Print.WHITE);
        input = scanner.nextLine().trim();
        if ("q".equals(input)) {
            return null;
        }
        user.setUsername(input);

        Print.printNoEnter("  email: ", Print.WHITE);
        input = scanner.nextLine().trim();
        if ("q".equals(input)) {
            return null;
        }
        user.setEmail(input);

        Print.printNoEnter("  number: ", Print.WHITE);
        input = scanner.nextLine().trim();
        if ("q".equals(input)) {
            return null;
        }
        user.setNumber(input);

        return user;
    }
}