package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.domain.repository.ModeratorRepository;
import ir.ac.kntu.util.Calendar;
import org.json.JSONObject;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.time.LocalDate;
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
            String jsonStr = resultSet.getString("admin_limits");
            if (jsonStr == null) {
                throw new Exception("admin limits for user " + user.getUserId() + " is null");
            }
            JSONObject jsonObject = new JSONObject(jsonStr);
            user.setAllowedReqType(jsonObject.getJSONArray("allowed_request_type"));
        }
        // moderator
        user.setCreatorId(resultSet.getInt("created_by"));
        user.setModeratorLevel(resultSet.getInt("moderator_level"));
        // block
        user.setUserBlocked(resultSet.getBoolean("isBlock"));
        // shop
        setShopDetailsForUser(user, resultSet);
        // user
        user.setSubscribedAt(getSubscribedAt(user.getUserId(), conn));
        user.setSubscribedUntil(getSubscribedUntil(user.getUserId(), conn));
        user.setSubscribed(subscribeStatus(user.getSubscribedAt(), user.getSubscribedUntil()));
        return user;
    }

    private void setShopDetailsForUser(User user, ResultSet resultSet) throws Exception {
        user.setNationalCode(resultSet.getString("national_code"));
        user.setShopName(resultSet.getString("shop_name"));
        user.setShopSerial(resultSet.getString("shop_serial"));
        user.setVerified(resultSet.getBoolean("verified"));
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

    @Override
    public void createAdmin(User user, String password) throws Exception {
        String query = "INSERT INTO users (username, password, email, number, name, role, admin_limits, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            stmt.setString(1, user.getUsername());
            stmt.setString(2, hashPassword(password));
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getNumber());
            stmt.setString(5, user.getName());
            stmt.setString(6, user.getRole());

            String limits = "{\"allowed_request_type\": " + user.getAllowedReqType().toString() + "}";

            stmt.setString(7, limits);
            stmt.setInt(8, user.getCreatorId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void createModerator(User user, String password) throws Exception {
        String query = "INSERT INTO users (username, password, email, number, name, role, created_by, moderator_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            stmt.setString(1, user.getUsername());
            stmt.setString(2, hashPassword(password));
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getNumber());
            stmt.setString(5, user.getName());
            stmt.setString(6, user.getRole());
            stmt.setInt(7, user.getCreatorId());
            stmt.setInt(8, user.getModeratorLevel());
            stmt.executeUpdate();
        }
    }

    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(5));
    }

    /// activities /////////////////////////////////////////////////////////////////
    @Override
    public List<User> getSellers() throws Exception {
        String query = "SELECT * FROM users WHERE role = 'seller'";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                ){
            try (ResultSet res = stmt.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (res.next()) {
                    users.add(getUserByResultSet(res, conn));
                }
                return users;
            }
        }
    }

    @Override
    public List<Product> getAllSellerOrderProducts(int userId, LocalDate startAt) throws Exception {
        StringBuilder query = new StringBuilder("""
                SELECT * FROM order_items  oi
                INNER JOIN products p ON oi.product_id = p.id
                INNER JOIN orders o ON oi.order_id = o.id
                WHERE p.seller_id = ?
                """);
        if (startAt != null) {
            query.append(" AND o.created_at >= ?");
        }
        query.append("\nORDER BY o.created_at DESC");

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query.toString());
                ){
            stmt.setInt(1, userId);
            if (startAt != null) {
                stmt.setDate(2, Date.valueOf(startAt));
            }

            List<Product> products = new ArrayList<>();
            try (ResultSet res = stmt.executeQuery()){
                while (res.next()) {
                    if ("pending".equals(res.getString("status"))) {
                        continue;
                    }
                    products.add(getOrderProductByResultSet(res));
                }
            }
            return products;
        }
    }

    private Product getOrderProductByResultSet(ResultSet res) throws Exception {
        Product product = new Product();
        product.setId(res.getInt("p.id"));
        product.setSellerUsername("seller_username");
        product.setSettleAmount(res.getLong("settle_amount"));
        product.setSettled(res.getBoolean("is_settled"));
        product.setOrderedCount(res.getInt("count"));
        product.setOrderId(res.getInt("order_id"));
        return product;
    }

    @Override
    public List<User> getUsers() throws Exception {
        String query = "SELECT * FROM users WHERE role = 'user'";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
        ){
            try (ResultSet res = stmt.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (res.next()) {
                    users.add(getUserByResultSet(res, conn));
                }
                return users;
            }
        }
    }

    @Override
    public List<Order> getAllUserOrders(int userId, LocalDate startAt) throws Exception {
        StringBuilder query = new StringBuilder("SELECT * FROM orders WHERE user_id = ?");
        if (startAt != null) {
            query.append(" AND created_at >= ?");
        }
        query.append("\nORDER BY created_at DESC");

        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query.toString());
        ){
            stmt.setInt(1, userId);
            if (startAt != null) {
                stmt.setDate(2, Date.valueOf(startAt));
            }

            List<Order> products = new ArrayList<>();
            try (ResultSet res = stmt.executeQuery()){
                while (res.next()) {
                    if ("pending".equals(res.getString("status"))) {
                        continue;
                    }
                    products.add(getOrderByResultSet(res));
                }
            }
            return products;
        }
    }

    private Order getOrderByResultSet(ResultSet res) throws Exception {
        Order order = new Order();

        order.setId(res.getInt("id"));
        order.setUserId(res.getInt("user_id"));
        order.setTotalPrice(res.getLong("total_price"));
        order.setSendPrice(res.getLong("send_price"));
        order.setDiscountAmount(res.getDouble("discount_amount"));

        return order;
    }
}
