package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.*;
import org.json.JSONObject;

import java.sql.*;
import java.util.*;

public class OrderRepositoryHelper {
    private final static OrderRepositoryHelper instance = new OrderRepositoryHelper();
    private OrderRepositoryHelper() {}
    public static OrderRepositoryHelper getInstance() {
        return instance;
    }

    private final int PLATFORM_WALLET = 1;

    public void settleOrderWithSeller(int sellerId, int sellerWallet) throws Exception {
        String selectQuery = "SELECT * FROM orders " +
                "INNER JOIN order_items ON orders.id = order_items.order_id " +
                "INNER JOIN products ON order_items.product_id = products.id " +
                "where products.seller_id = ? AND order_items.is_settled = FALSE AND " +
                "(orders.status = 'paid' OR orders.status = 'shipped' OR orders.status = 'delivered')";
        try (
                Connection conn = DbConnect.getConnection();
        ){
            try (
                    PreparedStatement select = conn.prepareStatement(selectQuery);
            ){
                conn.setAutoCommit(false);
                select.setInt(1, sellerId);
                try (
                        ResultSet selectResult = select.executeQuery();
                ){
                    conn.setAutoCommit(false);
                    while (selectResult.next()) {
                        double settleAmount = selectResult.getDouble("order_items.settle_amount");
                        int count = selectResult.getInt("order_items.count");
                        double amount = settleAmount * count * 0.9D; // 10% fee for platform
                        if (amount <= 0) {
                            continue;
                        }
                        settleOrderOperation(conn, selectResult, sellerWallet, amount);
                    }
                    conn.commit();
                    conn.setAutoCommit(true);
                }
            }
        }
    }

    private void settleOrderOperation(Connection conn, ResultSet result, int sellerWallet, double amount) throws Exception {
        int orderId = result.getInt("orders.id");
        int productId = result.getInt("products.id");
        int count = result.getInt("order_items.count");

        String settleQuery = "UPDATE order_items SET is_settled = TRUE WHERE order_id = ? AND product_id = ?";
        String addTransactionQu = "INSERT INTO transactions (type, amount, sender_wallet_id, receiver_wallet_id, note) VALUES (?, ?, ?, ?, ?)";
        String transferPlmQu = "UPDATE wallets SET balance = balance - ? WHERE id = ?";
        String transferSelQu = "UPDATE wallets SET balance = balance + ? WHERE id = ?";
        try (
                PreparedStatement setSettleTrue = conn.prepareStatement(settleQuery);
                PreparedStatement addTransaction = conn.prepareStatement(addTransactionQu);
                PreparedStatement transferPlatform = conn.prepareStatement(transferPlmQu);
                PreparedStatement transferSeller = conn.prepareStatement(transferSelQu);
        ){
            setSettleTrue.setInt(1, orderId);
            setSettleTrue.setInt(2, productId);
            setSettleTrue.executeUpdate();

            addTransaction.setString(1, "transfer");
            addTransaction.setDouble(2, amount);
            addTransaction.setInt(3, PLATFORM_WALLET);
            addTransaction.setInt(4, sellerWallet);
            addTransaction.setString(5, "Order settled for order ID: " + orderId +
                    ", product ID: " + productId + " count: " + count + " with 10% fee");
            addTransaction.executeUpdate();

            transferPlatform.setDouble(1, amount);
            transferPlatform.setInt(2, PLATFORM_WALLET);

            transferSeller.setDouble(1, amount);
            transferSeller.setInt(2, sellerWallet);

            transferPlatform.executeUpdate();
            transferSeller.executeUpdate();
        }
    }

    public List<Order> getSellerOrders(int sellerId) throws Exception {
        String query = "SELECT * FROM orders " +
                "INNER JOIN order_items ON orders.id = order_items.order_id " +
                "INNER JOIN products ON order_items.product_id = products.id " +
                "INNER JOIN users ON orders.user_id = users.userId " +
                "WHERE products.seller_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement select = conn.prepareStatement(query);
        ){
            select.setInt(1, sellerId);
            try (
                    ResultSet selectResult = select.executeQuery();
            ){
                Map<Integer,Order> orders = new HashMap<>();
                while (selectResult.next()) {
                    int orderId = selectResult.getInt("orders.id");
                    if (!orders.containsKey(orderId)) {
                        orders.put(orderId,getOrderByResult(conn, selectResult));
                    } else {
                        Order order = orders.get(orderId);
                        Product prod = getProductFromResult(selectResult);
                        order.getProducts().put(prod,selectResult.getInt("order_items.count"));
                    }
                }
                return new ArrayList<>(orders.values());
            }
        }
    }

    private Order getOrderByResult(Connection conn, ResultSet selectResult) throws Exception {
        Order order = new Order();
        Map<Product, Integer> products = new HashMap<>();
        Product prod = getProductFromResult(selectResult);
        products.put(prod, selectResult.getInt("order_items.count"));
        order.setProducts(products);

        order.setId(selectResult.getInt("orders.id"));
        order.setUserId(selectResult.getInt("orders.user_id"));
        order.setStatus(selectResult.getString("orders.status"));
        order.setCreatedAt(selectResult.getTimestamp("orders.created_at"));
        order.setBuyerEmail(selectResult.getString("users.email"));
        int addressId = selectResult.getInt("orders.address_id");
        order.setAddress(loadAddress(conn, addressId));

        return order;
    }

    private Product getProductFromResult(ResultSet result) throws Exception {
        int productId = result.getInt("products.id");
        String productName = result.getString("products.name");
        Product product = new Product();
        product.setId(productId);
        product.setName(productName);
        product.setPrice(result.getLong("order_items.settle_amount"));
        product.setSettled(result.getBoolean("order_items.is_settled"));
        return product;
    }

    private Address loadAddress(Connection conn, int addressId) throws Exception {
        return DbAddressRepository.getInstance().getAddressById(conn,addressId);
    }

    public void rateProduct(int orderId, int productId, int rate, String comment) throws Exception {
        String query = "UPDATE order_items SET user_rate = ?, user_comment = ? WHERE order_id = ? AND product_id = ?";
        String query2 = "UPDATE products SET " +
                "average_rate = COALESCE(average_rate, 0) + ( ? - COALESCE(average_rate, 0) ) / ( COALESCE(rate_count, 0) + 1 ), " +
                "rate_count = COALESCE(rate_count,0) + 1 " +
                "WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query);
                PreparedStatement sql2 = conn.prepareStatement(query2)
        ) {
            sql.setInt(1, rate);
            if (comment == null || comment.isBlank()) {
                sql.setNull(2, Types.VARCHAR);
            } else {
                sql.setString(2, comment);
            }
            sql.setInt(3, orderId);
            sql.setInt(4, productId);
            sql.executeUpdate();

            sql2.setInt(1, rate);
            sql2.setInt(2, productId);
            sql2.executeUpdate();
        }
    }

    public List<Order> getAllOrders() throws Exception {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT orders.*, users.email, users.name FROM orders " +
                "INNER JOIN users ON orders.user_id = users.userId";
        try (Connection conn = DbConnect.getConnection();
             PreparedStatement sql = conn.prepareStatement(query)
        ) {
            try (ResultSet resultSet = sql.executeQuery()) {
                while (resultSet.next()) {
                    Order order = new Order();
                    order.setId(resultSet.getInt("orders.id"));
                    order.setUserId(resultSet.getInt("orders.user_id"));
                    order.setTotalPrice(resultSet.getLong("orders.total_price"));
                    order.setSendPrice(resultSet.getLong("orders.send_price"));
                    order.setStatus(resultSet.getString("orders.status"));
                    order.setCreatedAt(resultSet.getTimestamp("orders.created_at"));
                    order.setUpdatedAt(resultSet.getTimestamp("orders.updated_at"));
                    order.setBuyerName(resultSet.getString("users.name"));
                    order.setBuyerEmail(resultSet.getString("users.email"));
                    int addressId = resultSet.getInt("orders.address_id");
                    order.setAddress(loadAddress(conn, addressId));
                    order.setDiscountAmount(resultSet.getDouble("discount_amount"));
                    order.setDiscount(DbDiscountRepository.getInstance().getDiscountById(conn, resultSet.getInt("discount_id"), order.getUserId()));

                    order.setProducts(loadOrderProducts(conn, order.getId()));
                    order.setHistories(loadOrderHistory(conn, order.getId()));

                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            throw new Exception(e);
        }
        return orders;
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

    private Map<Product, Integer> loadOrderProducts(Connection conn, int orderId) throws Exception {
        String query = "SELECT * FROM order_items " +
                "INNER JOIN products ON order_items.product_id = products.id " +
                "INNER JOIN categories ON products.category_id = categories.id " +
                "INNER JOIN users ON users.userId = products.seller_id " +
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
        product.setShopName(resultSet.getString("users.shop_name"));
        product.setShopSerial(resultSet.getString("users.shop_serial"));
        product.setName(resultSet.getString("products.name"));
        product.setDescription(resultSet.getString("products.description"));
        product.setPrice(resultSet.getLong("order_items.settle_amount"));
        product.setAvailable(resultSet.getBoolean("products.available"));
        product.setUserRate(resultSet.getInt("order_items.user_rate"));
        product.setSettled(resultSet.getBoolean("order_items.is_settled"));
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

    public void setOrderDiscount(int orderId, int discountId, double discountAmount) throws Exception {
        String query = "UPDATE orders SET discount_id = ?, discount_amount = ? WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query);
        ) {
            sql.setInt(1, discountId);
            sql.setDouble(2, discountAmount);
            sql.setInt(3, orderId);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public void setOrderDiscountToSubscribed(int orderId, double discountAmount) throws Exception {
        String query = "UPDATE orders SET discount_id = NULL, discount_amount = ? WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query);
        ) {
            sql.setDouble(1, discountAmount);
            sql.setInt(2, orderId);
            sql.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public Order getOrderById(int orderId) throws Exception {
        String query = "SELECT * FROM orders WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement sql = conn.prepareStatement(query);
        ) {
            sql.setInt(1, orderId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    Order order = new Order();
                    order.setId(resultSet.getInt("id"));
                    order.setUserId(resultSet.getInt("user_id"));
                    order.setTotalPrice(resultSet.getLong("total_price"));
                    order.setSendPrice(resultSet.getLong("send_price"));
                    order.setDiscountAmount(resultSet.getDouble("discount_amount"));
                    order.setStatus(resultSet.getString("status"));

                    return order;
                } else {
                    throw new Exception("Order not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public Order getOrderById(Connection conn, int orderId) throws Exception {
        String query = "SELECT * FROM orders WHERE id = ?";
        try (
                PreparedStatement sql = conn.prepareStatement(query);
        ) {
            sql.setInt(1, orderId);
            try (ResultSet resultSet = sql.executeQuery()) {
                if (resultSet.next()) {
                    Order order = new Order();
                    order.setId(resultSet.getInt("id"));
                    order.setUserId(resultSet.getInt("user_id"));
                    order.setTotalPrice(resultSet.getLong("total_price"));
                    order.setSendPrice(resultSet.getLong("send_price"));
                    order.setDiscountAmount(resultSet.getDouble("discount_amount"));

                    Discount discount = new Discount();
                    discount.setId(resultSet.getInt("discount_id"));
                    order.setDiscount(discount);

                    order.setStatus(resultSet.getString("status"));

                    return order;
                } else {
                    throw new Exception("Order not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public void changeDiscountUses(Connection conn, int orderId) throws Exception {
        int discountId = getOrderById(conn, orderId).getDiscount().getId();

        String query = "UPDATE discount SET used_count = used_count + 1 WHERE id = ?";
        try (
                PreparedStatement updateDiscount = conn.prepareStatement(query)
        ) {
            updateDiscount.setInt(1, discountId);
            updateDiscount.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public double getOrderPrice(Connection conn, int orderId) throws Exception {
        String getOrdPriceQu = "SELECT total_price, send_price, id FROM orders WHERE id = ?";
        try (
                PreparedStatement getOrderPrice = conn.prepareStatement(getOrdPriceQu)
        ) {
            getOrderPrice.setInt(1, orderId);
            try (ResultSet rsGetOrderPrice = getOrderPrice.executeQuery()) {
                if (!rsGetOrderPrice.next()) {
                    throw new Exception("Order not found or order prices not available");
                }
                return (double) (rsGetOrderPrice.getLong("total_price") + rsGetOrderPrice.getLong("send_price"));
            }
        }
    }
}
