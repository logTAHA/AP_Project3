package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Order;

import java.util.List;

public interface OrderRepository {
    void submitOrder(Order order) throws Exception;

    List<Order> getAllOrders() throws Exception;

    List<Order> getOrders(int userId) throws Exception;

    void payOrder(int orderId, int senderWalletId) throws Exception;

    boolean isUserAllowToPayOrder(int orderId, int userId) throws Exception;

    boolean isUserAllowToDeliverUpdate(int orderId, int userId) throws Exception;

    boolean isUserAllowToRateProduct(int orderId, int productId) throws Exception;

    boolean isOrderForUser(int orderId, int userId) throws Exception;

    void updateOrderStatus(String status, int orderId, int userId) throws Exception;

    void rateProduct(int orderId, int productId, int rate, String comment) throws Exception;

    void settleOrderWithSeller(int sellerId, int sellerWallet) throws Exception;

    List<Order> getOrdersSeller(int sellerId) throws Exception;

    void setOrderDiscount(int orderId, int discountId, double discountAmount) throws Exception;

    void setOrderDiscountToSubscribed(int orderId, double discountAmount) throws Exception;

    Order getOrderById(int orderId) throws Exception;
}
