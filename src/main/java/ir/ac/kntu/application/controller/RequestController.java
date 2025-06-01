package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.RequestService;
import ir.ac.kntu.domain.model.Request;

import java.util.List;

public class RequestController {
    private final static RequestController instance = new RequestController();

    private RequestController() {
    }

    public static RequestController getInstance() {
        return instance;
    }

    private final RequestService reqCon = RequestService.getInstance();
    private final CurrentUser currUser = CurrentUser.getInstance();

    public List<Request> getRequests() throws Exception {
        try {
            return reqCon.getRequests(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting requests");
        }
    }

    public void addRequest(String message) throws Exception {
        if (message == null || message.isEmpty()) {
            throw new Exception("Message cannot be empty");
        }
        try {
            reqCon.addRequest(message, currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while adding request");
        }
    }
}
