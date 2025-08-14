package ir.ac.kntu.infrastructure.presentation.cli.admin.pages;

import ir.ac.kntu.application.controller.RequestController;
import ir.ac.kntu.application.controller.UserController;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.RequestType;
import ir.ac.kntu.domain.model.dto.user.UserDto;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import org.json.JSONArray;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class RequestsPage {
    private Scanner scanner;
    private List<Request> requests;
    private RequestController requestCon = RequestController.getInstance();
    private UserController userCon;
    private UserDto user;

    public RequestsPage(Scanner scanner) {
        this.scanner = scanner;
        userCon = UserController.getInstance();
        try {
            user = userCon.updateUserStatus();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }


    public void run() {
        while (true) {
            clear();
            updateRequests();
            printAdminAllowedRequestTypes();

            if (requests.isEmpty()) {
                Print.print("No requests to process.", Print.YELLOW);
                waitForKey();
                return;
            }

            Print.print("All Requests:", Print.lightPURPLE);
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

    private void printAdminAllowedRequestTypes() {
        JSONArray types = user.getAllowedReqType();
        if (types == null || types.isEmpty()) {
            Print.print("You not allowed for any request types", Print.YELLOW);
            return;
        }
        Print.print("You allowed for review this request types:", Print.GREEN);
        for (int i = 0; i < types.length(); i++) {
            Print.printNoEnter((i+1) + ". " + types.getString(i), (i%2 == 0) ? Print.lightSKY : Print.lightPURPLE);

            boolean isLast = (i == types.length() - 1);
            boolean endOfRow = (i % 3 == 2);

            if (!isLast && !endOfRow) {
                Print.printNoEnter(" | ", Print.GRAY);
            }

            if (endOfRow || isLast) {
                System.out.println();
            }
        }
        System.out.println();
    }

    private void updateRequests() {
        try {
            requests = requestCon.getAllRequests();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
        Comparator<Request> comp = Comparator
                .comparing((Request request) -> "pending".equals(request.getStatus()),Comparator.reverseOrder())
                .thenComparing(Request::getCreateTime);
        requests.sort(comp);
    }

    private void printRequests() {
        for (Request request : requests) {
            Print.print("------------------------------------------------", Print.GRAY);
            Print.print("Request ID: " + request.getId(), Print.WHITE);
            String typeColor = getTypeColor(request.getType());
            Print.print("Request Type: " + request.getType().name().toLowerCase().replace("_", " "), typeColor);
            String statusColor = switch (request.getStatus()) {
                case "pending", "pre_response_sent" -> Print.YELLOW;
                case "accepted" -> Print.GREEN;
                case "rejected" -> Print.RED;
                default -> Print.MAGENTA;
            };
            Print.print("Request Status: " + request.getStatus() + "\n", statusColor);
        }
    }

    private String getTypeColor(RequestType type) {
        return switch (type) {
            case REGISTER_SHOP -> Print.MAGENTA;
            case PRODUCT_QUALITY_REPORT -> Print.RED;
            case DISCREPANCY_ORDER_PRODUCT -> Print.lightPURPLE;
            case ORDER_NOT_DELIVERED -> Print.CYAN;
            case SETTING_PROBLEM -> Print.BLUE;
            case OTHER -> Print.WHITE;
        };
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
        Print.print("Request Type: " + request.getType().name().toLowerCase().replace("_", " "), getTypeColor(request.getType()));
        String statusColor = switch (request.getStatus()) {
            case "pending", "pre_response_sent" -> Print.YELLOW;
            case "accepted" -> Print.GREEN;
            case "rejected" -> Print.RED;
            default -> Print.MAGENTA;
        };
        Print.print("\nRequest Status: " + request.getStatus() + "\n", statusColor);
        Print.print("Request Message:", Print.GRAY);
        Print.print(request.getMessage() + "\n", Print.WHITE);
        if (request.getResponse() != null) {
            Print.print("Request Response:", Print.GRAY);
            Print.print(request.getResponse() + "\n", Print.WHITE);
        }
        Print.print("Create Time: " + request.getCreateTime(), Print.GRAY);
        if (request.getResponseTime() != null) {
            Print.print("Response Time: " + request.getResponseTime(), Print.GRAY);
        }
        Print.print("\n- - User Info - - - - - - - - - - - - - - - - - - - - - - - - - ",Print.GRAY);
        printUserInfo(request.getUserId());
        System.out.println();

        requestDetailOperator(request);
    }

    private void printUserInfo(int userId) {
        try {
            Print.print("User ID: " + userId, Print.WHITE);
            Print.print("Username: " + userCon.getUserUsername(userId), Print.CYAN);
            Print.print("Email: " + userCon.getUserEmail(userId), Print.CYAN);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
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
