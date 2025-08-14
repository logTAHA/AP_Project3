package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.repository.RequestRepository;
import ir.ac.kntu.infrastructure.database.DbRequestRepository;

import java.util.List;

public class RequestService {
    private final static RequestService instance = new RequestService();

    private RequestService() {}

    public static RequestService getInstance() {
        return instance;
    }

    private final RequestRepository reqRep = DbRequestRepository.getInstance();

    public List<Request> getAllRequests() throws Exception {
        return reqRep.getAllRequests();
    }

    public List<Request> getRequests(int userId) throws Exception {
        return reqRep.getAllUserRequests(userId);
    }

    public void addRequest(Request request) throws Exception {
        reqRep.addRequest(request);
    }

    public void updateToPreResponseSent(int requestID) throws Exception {
        reqRep.updateToPreResponseSent(requestID);
    }

    public void responseRequest(Request request, boolean isAccepted, String responseMessage) throws Exception {
        reqRep.responseRequest(request, isAccepted, responseMessage);
    }
}
