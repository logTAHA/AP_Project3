package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.RequestController;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.util.List;
import java.util.Scanner;

public class RequestPage {
    private List<Request> requests;
    private RequestController reqCon = RequestController.getInstance();
    private Scanner scanner;

    public RequestPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            clear();
            if (!updateRequests()) {
                waitForKey();
                return;
            }
            printRequests();
            printOptions();
            String input = scanner.nextLine().trim().toLowerCase();
            switch (input) {
                case "q" -> {
                    return;
                }
                case "a" -> {
                    addRequest();
                    waitForKey();
                    continue;
                }
                default -> {}
            }
            openRequestDetail(input);
        }
    }

    private boolean updateRequests() {
        try {
            requests = reqCon.getRequests();
        } catch (Exception e) {
            Print.print("Error fetching requests: " + e.getMessage(), Print.RED);
            return false;
        }
        return true;
    }

    private void openRequestDetail(String input) {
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
        requestDetail(requestId, false);
        waitForKey();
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

    private void printOptions() {
        Print.print("a - Add Request", Print.lightSKY);
        Print.print("q - Quit", Print.RED);
        Print.printNoEnter("Or enter Request ID to view details: ", Print.WHITE);
    }

    private boolean isRequestIdExists(int requestId) {
        return requests.stream().anyMatch(r -> r.getId() == requestId);
    }

    public void requestDetail(int requestId, boolean foreignAccess) {
        clear();
        if (foreignAccess) {
            updateRequests();
        }
        Request request = requests.stream().filter(r -> r.getId() == requestId).findFirst().orElse(null);
        if (request == null) {
            Print.print("Request not found", Print.RED);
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

        if (foreignAccess) {
            waitForKey();
        }
    }

    private void addRequest() {
        clear();
        Print.printNoEnter("Enter your request message: ", Print.WHITE);
        String message = scanner.nextLine().trim();

        try {
            reqCon.addRequest(message);
            Print.print("Request added successfully", Print.GREEN);
        } catch (Exception e) {
            Print.print("Error adding request: " + e.getMessage(), Print.RED);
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
