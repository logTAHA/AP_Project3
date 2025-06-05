package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
            addTransaction.setString(5, "Order settled for order ID: " + orderId + ", product ID: " + productId + " with 10% fee");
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
}
