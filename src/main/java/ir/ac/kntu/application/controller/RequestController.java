package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.RequestService;
import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.RequestType;
import org.json.JSONArray;

import java.util.ArrayList;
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
            List<Request> requests = reqSer.getAllRequests();
            adminAllowedRequestsTypes(requests);
            return requests;
        } catch (Exception e) {
            throw new Exception("Error while getting all requests");
        }
    }

    private void adminAllowedRequestsTypes(List<Request> requests) {
        // convert string to Request types
        List<RequestType> types = new ArrayList<RequestType>();
        JSONArray stringTypes = currUser.getAllowedReqType();
        if (stringTypes == null || stringTypes.isEmpty()) {
            requests.clear();
            return;
        }
        for (int i = 0; i < stringTypes.length(); i++) {
            RequestType type = RequestType.valueOf(stringTypes.getString(i));
            types.add(type);
        }

        requests.removeIf(request -> !types.contains(request.getType()));
    }

    public List<Request> getRequests() throws Exception {
        try {
            return reqSer.getRequests(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting requests");
        }
    }

    public void addRequest(Request request) throws Exception {
        if (request.getMessage() == null || request.getMessage().isEmpty()) {
            throw new Exception("Message cannot be empty");
        }
        request.setUserId(currUser.getUserId());
        try {
            reqSer.addRequest(request);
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

        responseMessage += "\nresponded by: " + currUser.getName() + "(" + currUser.getUserId() + ")";

        try {
            reqSer.responseRequest(request, isAccepted, responseMessage);
        } catch (Exception e) {
            throw new Exception("Error while responding to request: " + e.getMessage());
        }
    }
}
