package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Request;
import ir.ac.kntu.domain.model.RequestType;
import ir.ac.kntu.domain.repository.RequestRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class DbRequestRepository implements RequestRepository {
    private final static DbRequestRepository instance = new DbRequestRepository();

    private DbRequestRepository() {}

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
                    request.setType(RequestType.typeOf(resultSet.getString("type")));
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
    public List<Request> getAllRequests() throws Exception {
        String query = "SELECT * FROM user_requests ORDER BY created_at DESC";
        try (
                Connection connection = DbConnect.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ) {
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                List<Request> requests = new java.util.ArrayList<>();
                while (resultSet.next()) {
                    Request request = new Request();
                    request.setId(resultSet.getInt("id"));
                    request.setUserId(resultSet.getInt("user_id"));
                    request.setType(RequestType.typeOf(resultSet.getString("type")));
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
    public void addRequest(Request request) throws Exception {
        String query = "INSERT INTO user_requests (user_id, type, status, message) VALUES (?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement addRequest = conn.prepareStatement(query)
        ) {
            addRequest.setInt(1, request.getUserId());
            addRequest.setString(2, request.getType().name());
            addRequest.setString(3, "pending");
            addRequest.setString(4, request.getMessage());
            addRequest.executeUpdate();
        } catch (Exception e) {
            throw new Exception("Error while adding request: " + e.getMessage());
        }
    }

    @Override
    public void updateToPreResponseSent(int requestId) throws Exception {
        String query = "UPDATE user_requests SET status = 'pre_response_sent' WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)
                ){
            stmt.setInt(1, requestId);
            stmt.executeUpdate();
        }
    }

    @Override
    public void responseRequest(Request request, boolean isAccepted, String responseMessage) throws Exception {
        String query = "UPDATE user_requests SET status = ?, response = ?, responded_at = NOW() WHERE id = ?";
        String query2 = "UPDATE users SET verified = ? WHERE userId = ?";
        String query3 = "INSERT INTO notifications (user_id, title, message, type, object_id) values (?, ?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement response = conn.prepareStatement(query);
                PreparedStatement setVerify = conn.prepareStatement(query2);
                PreparedStatement addNotification = conn.prepareStatement(query3)
        ){
            response.setString(1, isAccepted ? "accepted" : "rejected");
            response.setString(2, responseMessage);
            response.setInt(3, request.getId());
            response.executeUpdate();

            if (request.getType() == RequestType.REGISTER_SHOP) {
                setVerify.setBoolean(1, isAccepted);
                setVerify.setInt(2, request.getUserId());
                setVerify.executeUpdate();
            }

            addNotification.setInt(1, request.getUserId());
            addNotification.setString(2, "Your request got responded");
            addNotification.setString(3, "Your request " + (isAccepted ? "accepted" : "rejected"));
            addNotification.setString(4, "review_request");
            addNotification.setInt(5, request.getId());
            addNotification.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}





