package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.repository.RequestRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class DbRequestRepository implements RequestRepository {
    private final static DbRequestRepository instance = new DbRequestRepository();

    private DbRequestRepository() {
    }

    public static DbRequestRepository getInstance() {
        return instance;
    }

    @Override
    public List<Request> getAllUserRequests(int userId) throws Exception {
        String query = "SELECT * FROM user_requests WHERE user_id = ? ORDER BY created_at DESC";
        try (
                Connection connection = DbConnect.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ) {
            preparedStatement.setInt(1, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                List<Request> requests = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    Request request = new Request();
                    request.setId(resultSet.getInt("id"));
                    request.setUserId(resultSet.getInt("user_id"));
                    request.setType(resultSet.getString("type"));
                    request.setStatus(resultSet.getString("status"));
                    request.setMessage(resultSet.getString("message"));
                    request.setResponse(resultSet.getString("response"));
                    request.setCreateTime(resultSet.getTimestamp("created_at"));
                    request.setResponseTime(resultSet.getTimestamp("responded_at"));
                    requests.add(request);
                }
                return requests;
            }
        } catch (Exception e) {
            throw new Exception("Error while getting user requests: " + e.getMessage());
        }
    }


    @Override
    public void addRequest(String message, int userId, String type) throws Exception {
        String query = "INSERT INTO user_requests (user_id, type, status, message) VALUES (?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement addRequest = conn.prepareStatement(query)
        ) {
            addRequest.setInt(1, userId);
            addRequest.setString(2, type);
            addRequest.setString(3, "pending");
            addRequest.setString(4, message);
            addRequest.executeUpdate();
        } catch (Exception e) {
            throw new Exception("Error while adding request: " + e.getMessage());
        }
    }
}
