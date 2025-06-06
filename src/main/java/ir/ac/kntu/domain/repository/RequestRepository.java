package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Request;

import java.util.List;

public interface RequestRepository {
    List<Request> getAllRequests() throws Exception;

    List<Request> getAllUserRequests(int userId) throws Exception;

    void addRequest(String message, int userId, String type) throws Exception;

    void responseRequest(Request request, boolean isAccepted, String responseMessage) throws Exception;
}
