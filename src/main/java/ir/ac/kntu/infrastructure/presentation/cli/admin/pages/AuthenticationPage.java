package ir.ac.kntu.infrastructure.presentation.cli.admin.pages;

import ir.ac.kntu.application.controller.RequestController;
import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class AuthenticationPage {
    private Scanner scanner;
    private List<Request> requests;
    private RequestController requestCon = RequestController.getInstance();
    private UserController userCon = UserController.getInstance();

    public AuthenticationPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            clear();
            updateRequests();

            if (requests.isEmpty()) {
                Print.print("No requests to process.", Print.YELLOW);
                waitForKey();
                return;
            }

            Print.print("Authentication Requests:", Print.lightPURPLE);
            printRequests();
            Print.print("Select request id", Print.WHITE);
            Print.print("q. quit", Print.RED);
            Print.printNoEnter("\nEnter your choice: ", Print.GRAY);
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                return;
            }
            requestOperator(input);
        }
    }

    private void updateRequests() {
        try {
            requests = requestCon.getAllRequests();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        requests = requests.stream().filter(request -> "REGISTER_SHOP".equals(request.getType())).collect(Collectors.toList());
        Comparator<Request> comp = Comparator
                .comparing((Request request) -> "pending".equals(request.getStatus()),Comparator.reverseOrder())
                .thenComparing(Request::getCreateTime);
        requests.sort(comp);
    }

    private void printRequests() {
        for (Request request : requests) {
            Print.print("\n------------------------------------------------", Print.GRAY);
            Print.print("Request ID: " + request.getId(), Print.WHITE);
            Print.print("Request Type: " + request.getType(), Print.WHITE);
            String statusColor = switch (request.getStatus()) {
                case "pending" -> Print.YELLOW;
                case "accepted" -> Print.GREEN;
                default -> Print.RED;
            };
            Print.print("Request Status: " + request.getStatus() + "\n", statusColor);
        }
    }

    private void requestOperator(String input) {
        int requestId;
        try {
            requestId = Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid input", Print.RED);
            waitForKey();
            return;
        }

        if (!isRequestIdExists(requestId)) {
            Print.print("Request ID does not exist", Print.RED);
            waitForKey();
            return;
        }

        requestDetail(requests.stream().filter(request -> request.getId() == requestId).findFirst().orElse(null));
    }

    private boolean isRequestIdExists(int requestId) {
        return requests.stream().anyMatch(request -> request.getId() == requestId);
    }

    private void requestDetail(Request request) {
        clear();
        if (request == null) {
            return;
        }
        Print.print("Request ID: " + request.getId(), Print.WHITE);
        Print.print("Request Type: " + request.getType(), Print.WHITE);
        String statusColor = switch (request.getStatus()) {
            case "pending" -> Print.YELLOW;
            case "accepted" -> Print.GREEN;
            default -> Print.RED;
        };
        Print.print("\nRequest Status: " + request.getStatus() + "\n", statusColor);
        Print.print("Request Message:\n" + request.getMessage(), Print.GRAY);
        if (request.getResponse() != null) {
            Print.print("Request Response:\n" + request.getResponse(), Print.WHITE);
        }
        Print.print("Create Time: " + request.getCreateTime(), Print.GRAY);
        if (request.getResponseTime() != null) {
            Print.print("Response Time: " + request.getResponseTime(), Print.GRAY);
        }
        Print.print("\n- - User Info - - - - - - - - - - - - - - - - - - - - - - - - - ",Print.GRAY);
        printUserInfo(request.getUserId());
        requestDetailOperator(request);
    }

    private void printUserInfo(int userId) {
        try {
            Print.print("User ID: " + userId, Print.WHITE);
            Print.print("Username: " + userCon.getUserUsername(userId), Print.CYAN);
            Print.print("Email: " + userCon.getUserEmail(userId), Print.CYAN);
            Print.print("Shop Name: " + userCon.getShopName(userId), Print.WHITE);
            Print.print("National Code: " + userCon.getShopNationalCode(userId), Print.WHITE);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        System.out.print("\n");
    }

    private void requestDetailOperator(Request request) {
        if (!"pending".equals(request.getStatus())) {
            Print.print("Request is already processed", Print.GREEN);
            waitForKey();
            return;
        }
        printDetailOptions();
        String input = scanner.nextLine().trim().toLowerCase();
        boolean isAccept;
        switch (input) {
            case "q" -> {
                return;
            }
            case "1" -> isAccept = true;
            case "2" -> isAccept = false;
            default -> {
                Print.print("Invalid input", Print.RED);
                waitForKey();
                return;
            }
        }
        Print.printNoEnter("Response message: ", Print.GRAY);
        String responseMessage = scanner.nextLine().trim();
        if (responseMessage.isEmpty()) {
            Print.print("Response message cannot be empty", Print.RED);
            waitForKey();
            return;
        }
        sendUpdateRequest(request,isAccept,responseMessage);
    }

    private void printDetailOptions() {
        Print.print("1. Accept Request", Print.GREEN);
        Print.print("2. Reject Request", Print.RED);
        Print.print("q. quit", Print.RED);
        Print.printNoEnter("\nEnter your choice: ", Print.GRAY);
    }

    private void sendUpdateRequest(Request request, boolean isAccept, String responseMessage) {
        try {
            requestCon.responseRequest(request, isAccept, responseMessage);
            Print.print("Request " + (isAccept ? "accepted" : "rejected") + " successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        waitForKey();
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
