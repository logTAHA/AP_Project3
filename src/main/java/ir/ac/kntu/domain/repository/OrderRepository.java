package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;

import java.util.List;
import java.util.Map;

public interface OrderRepository {
    void submitOrder(int userId, Long totalPrice, Long sendPrice, int addressId, Map<Product, Integer> products) throws Exception;

    List<Order> getOrders(int userId) throws Exception;

    void payOrder(int orderId, int senderWalletId) throws Exception;

    boolean isUserAllowToPayOrder(int orderId, int userId) throws Exception;

    boolean isUserAllowToDeliverUpdate(int orderId, int userId) throws Exception;

    boolean isUserAllowToRateProduct(int orderId, int productId) throws Exception;

    boolean isOrderForUser(int orderId, int userId) throws Exception;

    void updateOrderStatus(String status, int orderId, int userId) throws Exception;

    void rateProduct(int orderId, int productId, int rate) throws Exception;
}
