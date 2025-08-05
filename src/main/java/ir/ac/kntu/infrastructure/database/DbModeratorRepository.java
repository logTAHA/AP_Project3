package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.domain.repository.ModeratorRepository;
import ir.ac.kntu.util.Calendar;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class DbModeratorRepository implements ModeratorRepository {
    private static ModeratorRepository instance = new DbModeratorRepository();

    private DbModeratorRepository() {}

    public static ModeratorRepository getInstance() {
        return instance;
    }

    @Override
    public List<User> getAllUsers() throws Exception {
        String query = "SELECT * FROM users";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ){
            List<User> users = new ArrayList<>();
            try (ResultSet resultSet = sql.executeQuery()) {
                while (resultSet.next()) {
                    users.add(getUserByResultSet(resultSet, conn));
                }
            }
            return users;
        }
    }

    @Override
    public User getUserById(int userId) throws Exception {
        String query = "SELECT * FROM users where userId = ?";

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)
                ){
            stmt.setInt(1, userId);
            try (ResultSet resultSet = stmt.executeQuery()) {
                resultSet.next();
                return getUserByResultSet(resultSet, conn);
            }
        }
    }


    private User getUserByResultSet(ResultSet resultSet, Connection conn) throws Exception {
        User user = new User();
        user.setUserId(resultSet.getInt("userId"));
        user.setUsername(resultSet.getString("username"));
        user.setEmail(resultSet.getString("email"));
        user.setNumber(resultSet.getString("number"));
        user.setName(resultSet.getString("name"));
        user.setCreateTime(resultSet.getTimestamp("createTime"));
        user.setLastLoginTime(resultSet.getTimestamp("lastLoginTime"));
        user.setRole(resultSet.getString("role"));
        // admin
        if ("admin".equals(user.getRole())) {
            JSONObject jsonObject = new JSONObject(resultSet.getString("admin_limits"));
            user.setAllowedReqType(jsonObject.getJSONArray("allowed_request_type"));
        }
        // moderator
        user.setCreatorId(resultSet.getInt("created_by"));
        user.setModeratorLevel(resultSet.getInt("moderator_level"));
        // block
        user.setUserBlocked(resultSet.getBoolean("isBlock"));
        // shop
        user.setNationalCode(resultSet.getString("national_code"));
        user.setShopName(resultSet.getString("shop_name"));
        user.setShopSerial(resultSet.getString("shop_serial"));
        user.setVerified(resultSet.getBoolean("verified"));
        // user
        user.setSubscribedAt(getSubscribedAt(user.getUserId(), conn));
        user.setSubscribedUntil(getSubscribedUntil(user.getUserId(), conn));
        user.setSubscribed(subscribeStatus(user.getSubscribedAt(), user.getSubscribedUntil()));
        return user;
    }

    private Timestamp getSubscribedAt(int userId, Connection conn) throws Exception {
        String query = "SELECT * FROM subscribe WHERE user_id = ? ORDER BY created_at DESC";
        try (PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getTimestamp("created_at");
                }
                return null;
            }
        }
    }

    private Timestamp getSubscribedUntil(int userId, Connection conn) throws Exception {
        String query = "SELECT * FROM subscribe WHERE user_id = ? ORDER BY created_at DESC";
        try (PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getTimestamp("expired_at");
                }
                return null;
            }
        }
    }

    private boolean subscribeStatus(Timestamp subscribedAt, Timestamp subscribedUntil) {
        if (subscribedAt == null || subscribedUntil == null) {
            return false;
        }

        LocalDateTime subAt = subscribedAt.toLocalDateTime();
        LocalDateTime subUntil = subscribedUntil.toLocalDateTime();
        LocalDateTime now = LocalDateTime.ofInstant(Calendar.now(), ZoneId.systemDefault());

        return !(subAt.isAfter(now) || now.isAfter(subUntil));
    }

    /// //////////////////////////////////////////////////////////////////////////////////////////
    @Override
    public void changeBlockStatus(boolean setToBlocked, int userId) throws Exception {
        String query = "UPDATE users SET isBlock = ? WHERE userId = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                ){
            stmt.setBoolean(1, setToBlocked);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    @Override
    public void changeAdminLimits(JSONObject limits, int targetId) throws Exception {
        String query = "UPDATE users SET admin_limits = ? WHERE userId = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            stmt.setString(1, limits.toString());
            stmt.setInt(2, targetId);
            stmt.executeUpdate();
        }
    }
}
