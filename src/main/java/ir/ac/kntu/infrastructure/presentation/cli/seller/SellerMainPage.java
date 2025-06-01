package ir.ac.kntu.infrastructure.presentation.cli.seller;

import ir.ac.kntu.application.controller.RequestController;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.util.List;
import java.util.Scanner;

public class SellerMainPage {
    public void run(UserDtoUser user, Scanner scanner) {
        if (user == null) {
            Print.print("Error to get user", Print.RED);
            return;
        }

        if (user.isVerified()) {
            runVerified();
        } else {
            runNotVerified();
        }
    }

    private void runVerified() {

    }

    private void runNotVerified() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
        Print.print("your shop registered", Print.GREEN);
        Print.print("your request: ", Print.WHITE);
        List<Request> requests;
        RequestController reqCon = RequestController.getInstance();
        try {
            requests = reqCon.getRequests();
        } catch (Exception e) {
            Print.print("Error: " + e, Print.RED);
            return;
        }
        if (requests.isEmpty()) {
            Print.print("Error happened", Print.YELLOW);
            return;
        }
        Print.printRequests(requests);
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}
