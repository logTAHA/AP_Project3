package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.domain.repository.ModeratorRepository;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
                PreparedStatement sql = conn.prepareStatement(query);
        ){
            List<User> users = new ArrayList<>();
            try (ResultSet resultSet = sql.executeQuery()) {
                while (resultSet.next()) {
                    users.add(getUserByResultSet(resultSet));
                }
            }
            return users;
        }
    }

    private User getUserByResultSet(ResultSet resultSet) throws Exception {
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
        return user;
    }
}
