package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.RequestController;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.RequestType;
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
        if (requests == null || requests.isEmpty()) {
            Print.print("You not send any request yet\n", Print.YELLOW);
            return;
        }

        for (Request request : requests) {
            Print.print("\n------------------------------------------------", Print.GRAY);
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
        Print.print("Request Type: " + request.getType().name().toLowerCase().replace("_", " "), getTypeColor(request.getType()));
        String statusColor = switch (request.getStatus()) {
            case "pending", "pre_response_sent" -> Print.YELLOW;
            case "accepted" -> Print.GREEN;
            default -> Print.RED;
        };
        Print.print("\nRequest Status: " + request.getStatus() + "\n", statusColor);
        printReqDetailMessageAndResponse(request);
        Print.print("Create Time: " + request.getCreateTime(), Print.GRAY);
        if (request.getResponseTime() != null) {
            Print.print("Response Time: " + request.getResponseTime(), Print.GRAY);
        }

        if (foreignAccess) {
            waitForKey();
        }
    }

    private void printReqDetailMessageAndResponse(Request request) {
        Print.print("Request Message:", Print.GRAY);
        Print.print(request.getMessage() + "\n", Print.WHITE);
        if (request.getResponse() != null) {
            Print.print("Request Response:", Print.GRAY);
            Print.print(request.getResponse() + "\n", Print.WHITE);
        }
    }

    private void addRequest() {
        clear();
        RequestType[] types = RequestType.values();
        for (int i = 0; i < types.length; i++) {
            if (types[i] == RequestType.REGISTER_SHOP) {
                continue;
            }
            Print.print(i + ") " + types[i].name().toLowerCase().replace("_", " "), (i%2 == 0) ? Print.lightSKY : Print.lightPURPLE);
        }
        Print.printNoEnter("Enter your subject: ", Print.WHITE);
        String type = scanner.nextLine().trim();
        int typeId;
        try {
            typeId = Integer.parseInt(type);
        } catch (Exception e) {
            Print.print("Enter a number", Print.RED);
            return;
        }
        if (typeId > types.length - 1 || types[typeId] == RequestType.REGISTER_SHOP) {
            Print.print("Invalid input", Print.RED);
            return;
        }
        Request request = new Request();
        request.setType(types[typeId]);

        Print.printNoEnter("Enter your request message: ", Print.WHITE);
        String message = scanner.nextLine().trim();

        request.setMessage(message);

        sendAddRequest(request);
    }

    private void sendAddRequest(Request request) {
        try {
            reqCon.addRequest(request);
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
