package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.repository.OrderRepository;
import ir.ac.kntu.infrastructure.database.DbOrderRepository;

import java.util.List;
import java.util.Map;

public class OrderService {
    private static final OrderService instance = new OrderService();

    private OrderService() {
    }

    public static OrderService getInstance() {
        return instance;
    }

    private final OrderRepository ordRep = DbOrderRepository.getInstance();

    public void submitOrder(int userId, Long totalPrice, Long sendPrice, int addressId, Map<Product, Integer> products) throws Exception {
        ordRep.submitOrder(userId, totalPrice, sendPrice, addressId, products);
    }

    public List<Order> getOrders(int userId) throws Exception {
        return ordRep.getOrders(userId);
    }

    public void payOrder(int orderId, int senderWalletId) throws Exception {
        ordRep.payOrder(orderId, senderWalletId);
    }

    public boolean isUserAllowToPayOrder(int orderId, int userId) throws Exception {
        return ordRep.isUserAllowToPayOrder(orderId, userId);
    }

    public boolean isUserAllowToDeliverUpdate(int orderId, int userId) throws Exception {
        return ordRep.isUserAllowToDeliverUpdate(orderId, userId);
    }

    public void updateOrderStatus(String status, int orderId, int userId) throws Exception {
        ordRep.updateOrderStatus(status, orderId, userId);
    }

    public boolean isUserAllowToRateProduct(int orderId, int productId) throws Exception {
        return ordRep.isUserAllowToRateProduct(orderId, productId);
    }

    public boolean isOrderForUser(int orderId, int userId) throws Exception {
        return ordRep.isOrderForUser(orderId, userId);
    }

    public void rateProduct(int orderId, int productId, int rate) throws Exception {
        ordRep.rateProduct(orderId, productId, rate);
    }
}
