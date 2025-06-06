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

    private final RequestService reqSer = RequestService.getInstance();
    private final CurrentUser currUser = CurrentUser.getInstance();

    public List<Request> getAllRequests() throws Exception {
        if (!"admin".equals(currUser.getRole())) {
            throw new Exception("Access denied: Only admin can view all requests");
        }

        try {
            return reqSer.getAllRequests();
        } catch (Exception e) {
            throw new Exception("Error while getting all requests");
        }
    }

    public List<Request> getRequests() throws Exception {
        try {
            return reqSer.getRequests(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting requests");
        }
    }

    public void addRequest(String message) throws Exception {
        if (message == null || message.isEmpty()) {
            throw new Exception("Message cannot be empty");
        }
        try {
            reqSer.addRequest(message, currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while adding request");
        }
    }

    // admin
    public void responseRequest(Request request, boolean isAccepted, String responseMessage) throws Exception {
        if (!"admin".equals(currUser.getRole())) {
            throw new Exception("Access denied: Only admin can respond to requests");
        }
        if (request == null) {
            throw new Exception("Request cannot be null");
        }
        if (responseMessage == null || responseMessage.isEmpty()) {
            throw new Exception("Response message cannot be empty");
        }

        try {
            reqSer.responseRequest(request, isAccepted, responseMessage);
        } catch (Exception e) {
            throw new Exception("Error while responding to request: " + e.getMessage());
        }
    }
}
