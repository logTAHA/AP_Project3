package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Request;

import java.util.List;

public interface RequestRepository {
    List<Request> getAllRequests() throws Exception;

    List<Request> getAllUserRequests(int userId) throws Exception;

    void addRequest(Request request) throws Exception;

    void updateToPreResponseSent(int requestId) throws Exception;

    void responseRequest(Request request, boolean isAccepted, String responseMessage) throws Exception;
}
