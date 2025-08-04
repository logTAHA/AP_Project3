package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.dto.user.UserDto;
import org.json.JSONArray;
import org.json.JSONObject;

import java.sql.*;

public class UserRepositoryHelper {
    private static final UserRepositoryHelper instance = new UserRepositoryHelper();

    private UserRepositoryHelper() {}

    public static UserRepositoryHelper getInstance() {
        return instance;
    }

    public boolean isUsernameExist(String username) throws Exception {
        String query = "SELECT 1 FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean doesUserExistByAny(String identifier) throws Exception {
        String query = "SELECT 1 FROM users WHERE username = ? OR email = ? OR number = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, identifier);
            sql.setString(2, identifier);
            sql.setString(3, identifier);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean isUserBlocked(String username) throws Exception {
        String query = "SELECT isBlock FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean("isBlock");
                } else {
                    throw new Exception("User not found2");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean isEmailExists(String email) throws Exception {
        String query = "SELECT 1 FROM users WHERE email = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, email);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean isShopSerialExists(String shopSerial) throws Exception {
        String query = "SELECT 1 FROM users WHERE shop_serial = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, shopSerial);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean isPhoneNumberExists(String number) throws Exception {
        String query = "SELECT 1 FROM users WHERE number = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, number);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean isShopNameExists(String shopName) throws Exception {
        String query = "SELECT 1 FROM users WHERE shop_name = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, shopName);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public boolean isNationalCodeExists(String nationalCode) throws Exception {
        String query = "SELECT 1 FROM users WHERE national_code = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, nationalCode);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public String getUsernameByIdentifier(String identifier) throws Exception {
        String query = "SELECT username FROM users WHERE username = ? OR email = ? OR number = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, identifier);
            sql.setString(2, identifier);
            sql.setString(3, identifier);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("username");
                }
                throw new Exception("User not found");
            }
        }
    }

    public String getUsernameById(int userId) throws Exception {
        String query = "SELECT username FROM users WHERE userId = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("username");
                }
                throw new Exception("User not found");
            }
        }
    }

    public String getEmail(String username) throws Exception {
        return getStringField("email", username);
    }

    public String getNumber(String username) throws Exception {
        return getStringField("number", username);
    }

    public String getName(String username) throws Exception {
        return getStringField("name", username);
    }

    public int getUserId(String username) throws Exception {
        String query = "SELECT userId FROM users WHERE username = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, username);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("userId");
                }
                throw new Exception("User not found5");
            }
        }
    }

    public double getUserBalance(int userId) throws Exception {
        String query = "SELECT balance FROM wallets WHERE user_id = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);

            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("balance");
                }
                return 0.0;
            }
        }
    }

    public String getUserRole(String username) throws Exception {
        return getNullableField("role", username);
    }

    public Timestamp getCreateTime(String username) throws Exception {
        return getTimestampField("createTime", username);
    }

    public Timestamp getLastLoginTime(String username) throws Exception {
        return getTimestampField("lastLoginTime", username);
    }

    private String getStringField(String field, String username) throws Exception {
        String query = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(field);
                }
                throw new Exception("User not found");
            }
        }
    }

    private String getNullableField(String field, String username) throws Exception {
        String query = "SELECT " + field + " FROM users WHERE username = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(field);
                }
                return null;
            }
        }
    }

    private Timestamp getTimestampField(String field, String username) throws Exception {
        String query = "SELECT " + field + " FROM users WHERE username = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getTimestamp(field);
                }
                return null;
            }
        }
    }

    public void addLog(String username, String action) throws Exception {
        String query = "INSERT INTO user_activity_log (username, action) VALUES (?, ?)";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, username);
            sql.setString(2, action);
            sql.executeUpdate();
        }
    }

    // shop info
    public String getShopFields(String field, String username) throws Exception {
        if (!"national_code".equals(field) && !"shop_name".equals(field) && !"shop_serial".equals(field)) {
            throw new Exception(field + " is not allow to get");
        }
        String query = "SELECT " + field + " FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(field);
                } else {
                    throw new Exception("User not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public String getUsernameByShopSerial(String shopSerial) throws Exception {
        String query = "SELECT username FROM users WHERE shop_serial = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setString(1, shopSerial);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("username");
                }
                return null;
            }
        }
    }

    public int insertShop(Connection conn, UserDto user, String hashedPassword) throws Exception {
        String query = "INSERT INTO users (username, password, email, number, name, national_code, shop_name, shop_serial, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'seller')";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, hashedPassword);
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getNumber());
            stmt.setString(5, user.getName());
            stmt.setString(6, user.getNationalCode());
            stmt.setString(7, user.getShopName());
            stmt.setString(8, user.getShopSerial());
            stmt.executeUpdate();

            try (ResultSet resultSet = stmt.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                } else {
                    throw new Exception("Failed to get generated user ID.");
                }
            }
        }
    }

    public Timestamp getSubscribedAt(int userId) throws Exception {
        String query = "SELECT * FROM subscribe WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getTimestamp("created_at");
                }
                return null;
            }
        }
    }

    public Timestamp getSubscribedUntil(int userId) throws Exception {
        String query = "SELECT * FROM subscribe WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getTimestamp("expired_at");
                }
                return null;
            }
        }
    }

    public JSONArray getAdminAllowedRequestTypes(String username) throws Exception {
        String query = "SELECT admin_limits FROM users WHERE username = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setString(1, username);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    String jsonString = resultSet.getString("admin_limits");
                    if (jsonString != null && !jsonString.isEmpty()) {
                        JSONObject jsonObject = new JSONObject(jsonString);
                        return jsonObject.getJSONArray("allowed_request_type");
                    } else {
                        return new JSONArray();
                    }
                } else {
                    throw new Exception("User not found");
                }
            }
        }
    }

    public int getUserModeratorLevel(int userId) throws Exception {
        String query = "SELECT moderator_level FROM users WHERE userId = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("moderator_level");
            }
        }
    }

    public int getUserCreatorId(int userId) throws Exception {
        String query = "SELECT created_by FROM users WHERE userId = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("created_by");
            }
        }
    }
}
