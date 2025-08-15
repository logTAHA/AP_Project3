package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.*;
import ir.ac.kntu.domain.repository.OrderRepository;
import org.json.JSONObject;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DbOrderRepository implements OrderRepository {
    private static final DbOrderRepository instance = new DbOrderRepository();

    private DbOrderRepository() {}

    public static DbOrderRepository getInstance() {
        return instance;
    }

    private OrderRepositoryHelper helper = OrderRepositoryHelper.getInstance();

    private final int PLATFORM_WALLET = 1;

    @Override
    public void submitOrder(Order order) throws Exception {
        String submitOrderQuery = "INSERT INTO orders (user_id, total_price, send_price, address_id) VALUES (?, ?, ?, ?)";
        String addHistoryQuery = "INSERT INTO order_history (order_id, status, note) VALUES (?, ?, ?)";
        String clearCartQuery = "DELETE FROM cart WHERE user_id = ?";

        try (Connection conn = DbConnect.getConnection()) {
            try (
                    PreparedStatement submitOrder = conn.prepareStatement(submitOrderQuery, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement addHistory = conn.prepareStatement(addHistoryQuery);
                    PreparedStatement clearCart = conn.prepareStatement(clearCartQuery)
            ) {
                conn.setAutoCommit(false);

                int orderId = insertOrderAndGetId(submitOrder, order);

                addProductsToOrder(conn, orderId, order.getProducts());

                addHistory.setLong(1, orderId);
                addHistory.setString(2, "pending");
                addHistory.setString(3, "Order submitted");
                addHistory.executeUpdate();

                clearCart.setInt(1, order.getUserId());
                clearCart.executeUpdate();

                conn.commit();
            } catch (Exception e) {
                throw new Exception("error to submit order: " + e);
            }
        }
    }

    private int insertOrderAndGetId(PreparedStatement submitOrder, Order order) throws Exception {
        submitOrder.setInt(1, order.getUserId());
        submitOrder.setLong(2, order.getTotalPrice());
        submitOrder.setLong(3, order.getSendPrice());
        submitOrder.setInt(4, order.getAddress().getId());

        submitOrder.executeUpdate();
        try (ResultSet resultSet = submitOrder.getGeneratedKeys()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            } else {
                throw new Exception("error to get order generated key");
            }
        }
    }

    private void addProductsToOrder(Connection conn, long orderId, Map<Product, Integer> products) throws Exception {
        String addProductsQuery = "INSERT INTO order_items (order_id, product_id, count, settle_amount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement addProducts = conn.prepareStatement(addProductsQuery)) {
            for (Map.Entry<Product, Integer> entry : products.entrySet()) {
                Product product = entry.getKey();
                int count = entry.getValue();
                addProducts.setLong(1, orderId);
                addProducts.setInt(2, product.getId());
                addProducts.setInt(3, count);
                addProducts.setLong(4, product.getPrice());
                addProducts.addBatch();
            }
            addProducts.executeBatch();
        }
    }

    @Override
    public List<Order> getAllOrders() throws Exception {
        return helper.getAllOrders();
    }

    @Override
    public List<Order> getOrders(int userId) throws Exception {
        List<Order> orders = new ArrayList<>();

        String query = "SELECT * FROM orders WHERE user_id = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                while (resultSet.next()) {
                    Order order = new Order();
                    order.setId(resultSet.getInt("id"));
                    order.setUserId(resultSet.getInt("user_id"));
                    order.setTotalPrice(resultSet.getLong("total_price"));
                    order.setSendPrice(resultSet.getLong("send_price"));
                    order.setStatus(resultSet.getString("status"));
                    order.setCreatedAt(resultSet.getTimestamp("created_at"));
                    order.setUpdatedAt(resultSet.getTimestamp("updated_at"));
                    order.setDiscountAmount(resultSet.getDouble("discount_amount"));
                    order.setDiscount(DbDiscountRepository.getInstance().getDiscountById(conn, resultSet.getInt("discount_id"), order.getUserId()));

                    int addressId = resultSet.getInt("address_id");
                    order.setAddress(loadAddress(conn, addressId));

                    order.setProducts(loadOrderProducts(conn, order.getId()));
                    order.setHistories(loadOrderHistory(conn, order.getId()));

                    orders.add(order);
                }
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
        return orders;
    }

    private Address loadAddress(Connection conn, int addressId) throws Exception {
        return DbAddressRepository.getInstance().getAddressById(conn,addressId);
    }

    private Map<Product, Integer> loadOrderProducts(Connection conn, int orderId) throws Exception {
        String query = "SELECT * FROM order_items " +
                "INNER JOIN products ON order_items.product_id = products.id " +
                "INNER JOIN categories ON products.category_id = categories.id " +
                "WHERE order_items.order_id = ?";
        Map<Product, Integer> products = new HashMap<>();
        try (PreparedStatement sql = conn.prepareStatement(query)) {
            sql.setInt(1, orderId);
            try (ResultSet resultSet = sql.executeQuery()) {
                while (resultSet.next()) {
                    Product product = extractProductFromResultSet(resultSet);
                    int count = resultSet.getInt("order_items.count");
                    products.put(product, count);
                }
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
        return products;
    }

    private Product extractProductFromResultSet(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getInt("products.id"));
        product.setSellerUsername(resultSet.getString("products.seller_username"));
        product.setName(resultSet.getString("products.name"));
        product.setDescription(resultSet.getString("products.description"));
        product.setPrice(resultSet.getLong("products.price"));
        product.setAvailable(resultSet.getBoolean("products.available"));
        product.setStock(resultSet.getInt("products.stock"));
        product.setWeightFactor(resultSet.getDouble("products.weight_factor"));
        product.setTotalPurchased(resultSet.getInt("products.total_purchased"));
        product.setCreateDate(resultSet.getTimestamp("products.created_at"));
        product.setUserRate(resultSet.getInt("order_items.user_rate"));
        product.setCategory(extractCategoryFromResultSet(resultSet));
        return product;
    }

    private Category extractCategoryFromResultSet(ResultSet resultSet) throws SQLException {
        Category category = new Category();
        category.setId(resultSet.getInt("categories.id"));
        category.setName(resultSet.getString("categories.name"));
        category.setParentId(resultSet.getInt("categories.parent_id"));
        String detail = resultSet.getString("categories.detail");
        JSONObject obj = new JSONObject(detail != null ? detail : "{}");
        category.setDetail(obj);
        return category;
    }

    private List<OrderHistory> loadOrderHistory(Connection conn, int orderId) throws Exception {
        String query = "SELECT * FROM order_history WHERE order_id = ?";
        List<OrderHistory> orderHistories = new ArrayList<>();
        try (
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, orderId);
            try (ResultSet resultSet = sql.executeQuery()) {
                while (resultSet.next()) {
                    OrderHistory ordH = new OrderHistory();
                    ordH.setId(resultSet.getInt("id"));
                    ordH.setStatus(resultSet.getString("status"));
                    ordH.setChangedAt(resultSet.getTimestamp("changed_at"));
                    ordH.setNote(resultSet.getString("note"));
                    orderHistories.add(ordH);
                }
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
        return orderHistories;
    }

    @Override
    public void payOrder(int orderId, int senderWalletId) throws Exception {
        try (Connection conn = DbConnect.getConnection()) {
            try {
                conn.setAutoCommit(false);
                processOrderPayment(conn, orderId, senderWalletId);
                conn.commit();
                conn.setAutoCommit(true);
            } catch (Exception e) {
                conn.rollback();
                throw new Exception("error to add transaction: " + e.getMessage(), e);
            }
        } catch (Exception e) {
            throw new Exception("error to pay order: " + e.getMessage(), e);
        }
    }

    private void processOrderPayment(Connection conn, int orderId, int senderWalletId) throws Exception {
        String userWalletQu = "UPDATE wallets SET balance = balance - ? WHERE id = ?";
        String platformWalletQu = "UPDATE wallets SET balance = balance + ? WHERE id = ?";

        double userBalance = getUserBalance(conn, senderWalletId);
        double orderPrice = getOrderPrice(conn, orderId);
        double discountAmount = getOrderDiscountAmount(conn, orderId);
        double finalOrderPrice = orderPrice - discountAmount;

        if (finalOrderPrice > userBalance) {
            throw new Exception("Order price exceeds balance");
        }

        int transactionId = addUserPayOrderTransaction(conn, finalOrderPrice, senderWalletId, orderId);

        try (
                PreparedStatement updateWallet = conn.prepareStatement(userWalletQu);
                PreparedStatement platformWallet = conn.prepareStatement(platformWalletQu)
        ) {
            updateWallet.setDouble(1, finalOrderPrice);
            updateWallet.setInt(2, senderWalletId);
            updateWallet.executeUpdate();

            platformWallet.setDouble(1, finalOrderPrice);
            platformWallet.setInt(2, PLATFORM_WALLET);
            platformWallet.executeUpdate();
        }

        updateAndAddLogOrderPayed(conn, orderId, transactionId);
        changeProductsCountAndTotalPurchased(conn, orderId);
        changeDiscountUses(conn, orderId);
    }

    private double getUserBalance(Connection conn, int walletId) throws Exception {
        String userBalanceQuery = "SELECT balance, id FROM wallets WHERE id = ?";
        try (
                PreparedStatement getUserBalance = conn.prepareStatement(userBalanceQuery)
        ) {
            getUserBalance.setInt(1, walletId);
            try (ResultSet rsGetUserBalance = getUserBalance.executeQuery()) {
                if (!rsGetUserBalance.next()) {
                    throw new Exception("Order not found or user balance not available");
                }
                return rsGetUserBalance.getDouble("balance");
            }
        }
    }

    private double getOrderPrice(Connection conn, int orderId) throws Exception {
        return helper.getOrderPrice(conn, orderId);
    }

    private double getOrderDiscountAmount(Connection conn, int orderId) throws Exception {
        String getOrdPriceQu = "SELECT discount_amount, id FROM orders WHERE id = ?";
        try (
                PreparedStatement getOrderPrice = conn.prepareStatement(getOrdPriceQu)
        ) {
            getOrderPrice.setInt(1, orderId);
            try (ResultSet rsGetOrderPrice = getOrderPrice.executeQuery()) {
                if (!rsGetOrderPrice.next()) {
                    throw new Exception("Order not found or order prices not available");
                }
                return rsGetOrderPrice.getDouble("discount_amount");
            }
        }
    }

    private int addUserPayOrderTransaction(Connection conn, double orderPrice, int senderWalletId, int orderId) throws Exception {
        String addTransQuery = "INSERT INTO transactions (type, amount, sender_wallet_id, receiver_wallet_id, note) " +
                "VALUES ('transfer', ?, ?, ?, ?)";
        try (
                PreparedStatement addTransaction = conn.prepareStatement(addTransQuery, Statement.RETURN_GENERATED_KEYS)
        ) {
            addTransaction.setDouble(1, orderPrice);
            addTransaction.setInt(2, senderWalletId);
            addTransaction.setInt(3, PLATFORM_WALLET);
            addTransaction.setString(4, "Order payment transaction Order ID: " + orderId);
            addTransaction.executeUpdate();

            try (ResultSet resultSet = addTransaction.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                } else {
                    throw new Exception("Order not found or user payment transaction not available");
                }
            }
        }
    }

    private void updateAndAddLogOrderPayed(Connection conn, int orderId, int transactionId) throws Exception {
        String updateOrderQuery = "UPDATE orders SET status = 'paid' WHERE id = ?";
        try (
                PreparedStatement updateOrder = conn.prepareStatement(updateOrderQuery)
        ) {
            updateOrder.setInt(1, orderId);
            updateOrder.executeUpdate();

            addLogOrderHistory(conn, orderId, "paid", "Order Paid Successfully Transaction ID: " + transactionId);
        }
    }

    private void addLogOrderHistory(Connection conn, int orderId, String status, String note) throws Exception {
        String addOrderHisQuery = "INSERT INTO order_history (order_id,status,note) VALUES (?,?,?)";
        try (
                PreparedStatement addLogOrder = conn.prepareStatement(addOrderHisQuery)
        ) {
            addLogOrder.setInt(1, orderId);
            addLogOrder.setString(2, status);
            addLogOrder.setString(3, note);
            addLogOrder.executeUpdate();
        }
    }

    private void changeProductsCountAndTotalPurchased(Connection conn, int orderId) throws Exception {
        Map<Product, Integer> products = loadOrderProducts(conn, orderId);
        String query = "UPDATE products SET stock = stock - ?, total_purchased = total_purchased + ? WHERE id = ?";
        try (
                PreparedStatement sql = conn.prepareStatement(query)
        ) {
            for (Map.Entry<Product, Integer> entry : products.entrySet()) {
                int productId = entry.getKey().getId();
                int count = entry.getValue();
                sql.setInt(1, count);
                sql.setInt(2, count);
                sql.setInt(3, productId);
                sql.executeUpdate();
            }
        }
    }

    private void changeDiscountUses(Connection conn, int orderId) throws Exception {
        helper.changeDiscountUses(conn, orderId);
    }

    @Override
    public boolean isUserAllowToPayOrder(int orderId, int userId) throws Exception {
        String query = "SELECT status, id, user_id FROM orders WHERE id = ? AND user_id = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, orderId);
            sql.setInt(2, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    String status = resultSet.getString("status");
                    return "pending".equals(status);
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error checking order payment permission: " + e.getMessage());
        }
    }

    @Override
    public boolean isOrderForUser(int orderId, int userId) throws Exception {
        String query = "SELECT status, id, user_id FROM orders WHERE id = ? AND user_id = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, orderId);
            sql.setInt(2, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new Exception("Error checking order payment permission: " + e.getMessage());
        }
    }

    @Override
    public void updateOrderStatus(String status, int orderId, int userId) throws Exception {
        String updateQuery = "UPDATE orders SET status = ? WHERE id = ? AND user_id = ?";
        try (
                Connection conn = DbConnect.getConnection()
        ) {
            try (
                    PreparedStatement updateOrderStatus = conn.prepareStatement(updateQuery)
            ) {
                conn.setAutoCommit(false);

                updateOrderStatus.setString(1, status);
                updateOrderStatus.setInt(2, orderId);
                updateOrderStatus.setInt(3, userId);
                updateOrderStatus.executeUpdate();

                addLogOrderHistory(conn, orderId, status, "Order Delivered");

                conn.commit();
                conn.setAutoCommit(true);
            } catch (Exception e) {
                conn.rollback();
            }
        }
    }

    @Override
    public boolean isUserAllowToDeliverUpdate(int orderId, int userId) throws Exception {
        String query = "SELECT status, id, user_id FROM orders WHERE id = ? AND user_id = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)
        ) {
            sql.setInt(1, orderId);
            sql.setInt(2, userId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    String status = resultSet.getString("status");
                    return "paid".equals(status);
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error checking order payment permission: " + e.getMessage());
        }
    }

    @Override
    public boolean isUserAllowToRateProduct(int orderId, int productId) throws Exception {
        String query = "SELECT order_id, product_id FROM order_items WHERE order_id = ? AND product_id = ?";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)) {

            sql.setInt(1, orderId);
            sql.setInt(2, productId);

            try (ResultSet resultSet = sql.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new Exception("Error checking order payment permission: " + e.getMessage());
        }
    }

    @Override
    public void rateProduct(int orderId, int productId, int rate, String comment) throws Exception {
        helper.rateProduct(orderId, productId, rate, comment);
    }

    @Override
    public void settleOrderWithSeller(int sellerId, int sellerWallet) throws Exception {
        helper.settleOrderWithSeller(sellerId, sellerWallet);
    }

    @Override
    public List<Order> getOrdersSeller(int sellerId) throws Exception {
        return helper.getSellerOrders(sellerId);
    }

    @Override
    public void setOrderDiscount(int orderId, int discountId, double discountAmount) throws Exception {
        helper.setOrderDiscount(orderId, discountId, discountAmount);
    }

    @Override
    public void setOrderDiscountToSubscribed(int orderId, double discountAmount) throws Exception {
        helper.setOrderDiscountToSubscribed(orderId, discountAmount);
    }

    @Override
    public Order getOrderById(int orderId) throws Exception {
        return helper.getOrderById(orderId);
    }

    public Order getOrderById(Connection conn, int orderId) throws Exception {
        return helper.getOrderById(conn, orderId);
    }
}