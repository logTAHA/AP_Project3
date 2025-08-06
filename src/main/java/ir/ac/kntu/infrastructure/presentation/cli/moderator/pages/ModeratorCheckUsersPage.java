package ir.ac.kntu.infrastructure.presentation.cli.moderator.pages;

import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.domain.model.RequestType;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.util.Calendar;
import org.json.JSONArray;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ModeratorCheckUsersPage {
    private Scanner scanner;

    public ModeratorCheckUsersPage(Scanner scanner) {
        this.scanner = scanner;
        addUserPage = new ModeratorAddUserPage(scanner);
    }

    private ModeratorController moderatorCon = ModeratorController.getInstance();
    private ModeratorAddUserPage addUserPage;
    private List<User> users = new ArrayList<>();

    // filter vars
    private String roleFilter = null;
    private String infoSearch = null; // username, email or number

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

            optionOperator(input);
        }
    }

    private void optionOperator(String input) {
        switch (input) {
            case "a" -> {
                searchInfoPage();
                return;
            }
            case "b" -> {
                roleFilterPage();
                return;
            }
            case "r" -> {
                resetSearchAndFilter();
                return;
            }
            case "f" -> {
                addUserPage.run();
                return;
            }
            default -> {}
        }

        openUserFullPage(input);
    }

    private void openUserFullPage(String input) {
        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("invalid input", Print.RED);
            Print.waitForKey();
            return;
        }
        if (users.stream().noneMatch(u -> u.getUserId() == choice)) {
            Print.print("user with id '" + choice +"' not found", Print.RED);
            Print.waitForKey();
            return;
        }
        users.stream().filter(u -> u.getUserId() == choice).findAny().ifPresent(this::userFullPage);
    }

    private void printOptions() {
        Print.print("\nenter user id", Print.WHITE);
        Print.print("a. search user" + (infoSearch == null ? " (by username, email or number)" : " (searched: " + infoSearch + ")"), infoSearch == null ? Print.WHITE : Print.BLUE);
        Print.print("b. filter by role" + (roleFilter != null ? " (filtered: " + roleFilter + ")" : ""), roleFilter == null ? Print.WHITE : Print.BLUE);
        Print.print("r. reset all changes", Print.WHITE);
        Print.print("f. add user", Print.lightPURPLE);
        Print.print("q. back", Print.RED);
        Print.printNoEnter("\nEnter your options: ", Print.GRAY);
    }

    private boolean updateUsers() {
        try {
            users = moderatorCon.getAllUsers();
            searchInfoEngine();
            roleFilterEngine();
            return true;
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            Print.waitForKey();
            return false;
        }
    }

    private void resetSearchAndFilter() {
        roleFilter = null;
        infoSearch = null;
        updateUsers();
    }

    private void searchInfoPage() {
        Print.clear();

        Print.printNoEnter("\nEnter username, email or number: ", Print.WHITE);
        String input = scanner.nextLine().trim();
        if (input.length() > 30) {
            Print.print("input is to long", Print.RED);
            Print.waitForKey();
            return;
        }
        if (input.isBlank() || "q".equals(input)) {
            return;
        }

        infoSearch = input;
    }

    private void searchInfoEngine() {
        if (infoSearch == null) {
            return;
        }

        users = users.stream().filter(u ->
                infoSearch.equals(u.getUsername()) ||
                infoSearch.equals(u.getEmail()) ||
                infoSearch.equals(u.getNumber())
                ).collect(Collectors.toList());
    }

    private void roleFilterPage() {
        Print.clear();

        System.out.println();
        Print.print(("user".equals(roleFilter) ? " " : "") + "1. User" + ("user".equals(roleFilter) ? " *" : ""), "user".equals(roleFilter) ? Print.BLUE : Print.WHITE);
        Print.print(("seller".equals(roleFilter) ? " " : "") + "2. Seller" + ("seller".equals(roleFilter) ? " *" : ""), "seller".equals(roleFilter) ? Print.BLUE : Print.WHITE);
        Print.print(("admin".equals(roleFilter) ? " " : "") + "3. Admin" + ("admin".equals(roleFilter) ? " *" : ""), "admin".equals(roleFilter) ? Print.BLUE : Print.WHITE);
        Print.print(("moderator".equals(roleFilter) ? " " : "") + "4. Moderator" + ("moderator".equals(roleFilter) ? " *" : ""), "moderator".equals(roleFilter) ? Print.BLUE : Print.WHITE);
        Print.print("r. remove filter", Print.YELLOW);
        Print.print("q. back", Print.RED);

        Print.printNoEnter("\nEnter your Option: ", Print.GRAY);

        String input = scanner.nextLine().trim().toLowerCase();
        if ("q".equals(input)) {
            return;
        }
        roleFilter = switch (input) {
            case "1" -> "user";
            case "2" -> "seller";
            case "3" -> "admin";
            case "4" -> "moderator";
            case "r" -> null;
            default -> {
                Print.print("invalid input", Print.RED);
                Print.waitForKey();
                yield roleFilter;
            }
        };
    }

    private void roleFilterEngine() {
        if (roleFilter == null) {
            return;
        }

        users = users.stream().filter(u -> roleFilter.equals(u.getRole())).collect(Collectors.toList());
    }

    private void printUsers() {
        if (users.isEmpty()) {
            Print.print("\nNo user found\n", Print.YELLOW);
            return;
        }

        for (int i = 0; i < users.size(); i++) {
            if (i < users.size() - 1) {
                Print.printUserCart(users.get(i), users.get(++i));
                System.out.println();
            } else {
                Print.printUserCart(users.get(i));
            }
        }
    }

    // user full page
    public void userFullPage(User user) {
        Print.clear();

        String color = Print.getUserRoleColor(user.getRole());
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        Print.print(user.getUsername() + " (id: " + user.getUserId() + ")\n", color);
        // general info
        printGeneralInfo(user, color);
        // security info
        Print.print("--Security-------------------------------------------------", color);
        Print.print("blocked: " + (user.isUserBlocked() ? "yes" : "no"), user.isUserBlocked() ? Print.RED : Print.GREEN);
        Print.print("Failed login attempts (resets to 0 after successful login): " + user.getFailedLoginAttemptCount(), Print.WHITE);
        Print.print("created at: " + dateFormatter.format(user.getCreateTime().toLocalDateTime()), Print.WHITE);
        Print.print("last login: " + dateFormatter.format(user.getLastLoginTime().toLocalDateTime()), Print.WHITE);
        if (user.getAccountLockUntil() != null) {
            Print.print("account locks until: " + dateFormatter.format(user.getAccountLockUntil().toLocalDateTime()), Print.YELLOW);
        }
        Print.print("", Print.WHITE);
        // role and dependencies
        Print.print("--Role and Dependencies------------------------------------", color);
        Print.print("role: " + user.getRole(), color);
        switch (user.getRole()) {
            case "user" -> printUserDependencies(user);
            case "seller" -> printShopDependencies(user);
            case "admin" -> printAdminDependencies(user);
            case "moderator" -> printModeratorDependencies(user);
            default -> Print.print("Invalid role: " + user.getRole(), Print.RED);
        }
        Print.print("", Print.WHITE);

        // operator
        userFullPageOption(user);
    }

    private void printGeneralInfo(User user, String color) {
        DecimalFormat numFormatter = new DecimalFormat("#,###");

        Print.print("--General Info---------------------------------------------", color);
        Print.print("name: " + user.getName(), Print.WHITE);
        Print.print("email: " + user.getEmail(), Print.WHITE);
        Print.print("number: " + user.getNumber(), Print.WHITE);
        Print.print("balance: " + numFormatter.format(user.getBalance()) + "\n", color);
    }

    private void printUserDependencies(User user) {
        Print.print("subscribed: " + (user.isSubscribed() ? "yes" : "no"), user.isSubscribed() ? Print.GREEN : Print.YELLOW);
        if (user.isSubscribed()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            Print.print("Start: " + formatter.format(user.getSubscribedAt().toLocalDateTime()), Print.WHITE);
            Print.print("Until: " + formatter.format(user.getSubscribedUntil().toLocalDateTime()), Print.lightPURPLE);
            LocalDateTime now = LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault());
            Print.print(ChronoUnit.DAYS.between(now, user.getSubscribedUntil().toLocalDateTime()) + " Days remaining", Print.BLUE);
        }
    }

    private void printShopDependencies(User user) {
        Print.print("verified: " + (user.isVerified() ? "yes" : "no"), user.isVerified() ? Print.GREEN : Print.YELLOW);
        Print.print("shop name: " + user.getShopName(), Print.lightSKY);
        Print.print("shop serial: " + user.getShopSerial(), Print.WHITE);
        Print.print("national code: " + user.getNationalCode(), Print.WHITE);
    }

    private void printAdminDependencies(User user) {
        JSONArray types = user.getAllowedReqType();
        if (types == null || types.isEmpty()) {
            Print.print("admin not allowed for any request types", Print.YELLOW);
            return;
        }
        Print.print("admin allowed for review this request types:", Print.WHITE);
        for (int i = 0; i < types.length(); i++) {
            Print.print("\t" + (i+1) + ": " + types.getString(i), i%2 == 0 ? Print.lightSKY : Print.lightPURPLE);
        }
        Print.print("created by: " + user.getCreatorId(), Print.WHITE);
    }

    private void printModeratorDependencies(User user) {
        Print.print("creator id: " + user.getCreatorId(), Print.WHITE);
        Print.print("level: " + user.getModeratorLevel(), Print.BLUE);
    }

    // full user page operators
    private void userFullPageOption(User user) {
        System.out.println();

        Print.print("a. " + (user.isUserBlocked() ? "unblock" : "block") + " this user", Print.RED);
        Print.print("b. change name", Print.WHITE);
        Print.print("c. change username", Print.WHITE);
        Print.print("d. change email", Print.WHITE);
        Print.print("e. change number", Print.WHITE);
        if ("admin".equals(user.getRole())) {
            Print.print("g. change admin limits", Print.WHITE);
        }
        Print.print("f. change password", Print.YELLOW);
        Print.print("q. back", Print.RED);


        Print.printNoEnter("\nEnter your option: ", Print.GRAY);

        // operate
        userFullPageOperator(user);
    }

    private void userFullPageOperator(User user) {
        String input = scanner.nextLine().trim().toLowerCase();

        switch (input) {
            case "q" -> {}
            case "a" -> changeBlockStatus(user);
            case "b" -> changeBasicInfo(user.getUserId(), "name");
            case "c" -> changeBasicInfo(user.getUserId(), "username");
            case "d" -> changeBasicInfo(user.getUserId(), "email");
            case "e" -> changeBasicInfo(user.getUserId(), "number");
            case "f" -> changeBasicInfo(user.getUserId(), "password");
            case "g" -> {
                if (!"admin".equals(user.getRole())) {
                    Print.print("Invalid option", Print.RED);
                    Print.waitForKey();
                    return;
                }
                changeAdminLimits(user);
            }
            default -> {
                Print.print("Invalid option", Print.RED);
                Print.waitForKey();
            }
        }
    }

    private void changeBlockStatus(User user) {
        try {
            moderatorCon.changeBlockStatus(!user.isUserBlocked(), user.getUserId());
            Print.print("User '" + user.getUserId() + "' " + (user.isUserBlocked() ? "unblocked" : "blocked") + " successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private void changeBasicInfo(int targetId, String field) {
        Print.clear();
        Print.printNoEnter("Enter the new " + field + " for user " + targetId + ": ", Print.WHITE);
        String newValue = scanner.nextLine().trim();

        if ("password".equals(field)) {
            Print.printNoEnter("Retype the password: ", Print.WHITE);
            String confirm = scanner.nextLine().trim();
            if (!confirm.equals(newValue)) {
                Print.print("passwords do not match", Print.RED);
                Print.waitForKey();
                return;
            }
        }

        Print.printNoEnter("Are you sure you wanna change user " + targetId + " " + field + " to '" + newValue + "'? [default n] ", Print.WHITE);
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (!"y".equals(confirm)) {
            Print.print("Operation canceled", Print.RED);
            Print.waitForKey();
            return;
        }

        try {
            moderatorCon.changeBasicInfo(targetId, field, newValue);
            Print.print("User '" + targetId + "' " + field + " changed to '" + newValue + "' successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        Print.waitForKey();
    }

    private void changeAdminLimits(User user) {
        if (!"admin".equals(user.getRole())) {
            Print.print("This user is not admin", Print.RED);
            Print.waitForKey();
            return;
        }

        Print.clear();
        printAdminDependencies(user);

        List<String> selectedTypes = getAdminLimitList();
        if (selectedTypes == null) {
            return;
        }

        sendNewAdminLimits(selectedTypes, user.getUserId());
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

    private String arrayLimitsString(List<String> limitsList) {
        StringBuilder limits = new StringBuilder("{\"allowed_request_type\": [");
        int counter = 0;
        for (String type : limitsList) {
            limits.append("\"").append(type).append("\"");
            if (counter < limitsList.size() - 1) {
                limits.append(", ");
            }
            counter++;
        }

        limits.append("]}");
        return limits.toString();
    }

    private void sendNewAdminLimits(List<String> limits, int targetId) {
        String newLimits = arrayLimitsString(limits);

        try {
            moderatorCon.changeAdminLimits(newLimits, targetId);
            Print.print("Admin limits changed successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }

        Print.waitForKey();
    }
}