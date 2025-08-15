package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.*;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.util.Calendar;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

public class OrderController {
    private static final OrderController instance = new OrderController();

    private OrderController() {
    }

    public static OrderController getInstance() {
        return instance;
    }

    private OrderService orderService = OrderService.getInstance();
    private ProductService productService = ProductService.getInstance();
    private WalletService walletService = WalletService.getInstance();
    private AddressService addressService = AddressService.getInstance();
    private DiscountService discountService = DiscountService.getInstance();
    private CurrentUser currentUser = CurrentUser.getInstance();

    private double SUB_DISCOUNT = 5D; // 5%

    public void submitOrder(int addressId) throws Exception {
        if (!"user".equals(currentUser.getRole())) {
            throw new Exception("You are not allow to submit an order");
        }
        if (currentUser.isUserBlocked()) {
            throw new Exception("You are blocked, you can't submit an order");
        }
        if (!addressService.isAddressValid(addressId)) {
            throw new Exception("Address is not valid");
        }

        Map<Product, Integer> products;
        try {
            products = getProductsInCart();
        } catch (Exception e) {
            throw new Exception("Unable to get products in cart");
        }

        if (!checkProductsForSubmitOrder(products)) {
            throw new Exception("Product is not valid, error from server");
        }

        Address adr;
        try {
            adr = addressService.getAddressById(addressId);
        } catch (Exception e) {
            throw new Exception("Error happened, try again later");
        }

        Order order = getOrderObject(products, adr);

        try {
            orderService.submitOrder(order);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    private Order getOrderObject(Map<Product, Integer> products, Address address) throws Exception {
        Order order = new Order();
        order.setUserId(currentUser.getUserId());
        order.setTotalPrice(calculateTotalPrice(products));
        order.setSendPrice(calculateSendPrice(products.keySet().stream().toList(), address));
        order.setAddress(address);
        order.setProducts(products);
        return order;
    }

    private Map<Product, Integer> getProductsInCart() throws Exception {
        return productService.getMapProductsInUserCartWithCount(currentUser.getUserId());
    }

    private boolean checkProductsForSubmitOrder(Map<Product, Integer> products) throws Exception {
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            Product product = entry.getKey();
            int count = entry.getValue();
            if (count <= 0 || count > 10 || product.getStock() < count) {
                return false;
            }
            if (!product.isAvailable() || productService.usernameNotExistOrBlocked(product.getSellerUsername())) {
                return false;
            }
            if (productService.getProductStock(product.getId()) < count) {
                return false;
            }
        }
        return true;
    }

    private long calculateTotalPrice(Map<Product, Integer> products) throws Exception {
        if (products == null || products.isEmpty()) {
            throw new Exception("Products are not valid, error from server");
        }
        return products.entrySet().stream().
                mapToLong(entry -> (long) entry.getKey().getPrice() * entry.getValue()).sum();
    }

    private long calculateSendPrice(List<Product> products, Address userAddress) throws Exception {
        if (products == null || products.isEmpty()) {
            throw new Exception("Products are not valid, error from server");
        }
        long sendPrice = 60000L;
        boolean isInSameCity = true;
        for (Product product : products) {
            Address productAddress;
            try {
                productAddress = productService.getProductAddressById(product.getId());
            } catch (Exception e) {
                throw new Exception("Product has problem, try again later");
            }
            if (productAddress == null) {
                throw new Exception("Products are not valid, error from server");
            }
            if (productAddress.isDeleted()) {
                throw new Exception("Product has problem, error from server");
            }
            if (!productAddress.getProvince().getName().equals(userAddress.getProvince().getName())) {
                isInSameCity = false;
                break;
            }
        }
        if (isInSameCity) {
            sendPrice /= 3;
        }
        if (currentUser.isSubscribed()) {
            sendPrice = (sendPrice == 60000) ? 20000 : 0;
        }
        return sendPrice;
    }

    public List<Order> getAllOrders() throws Exception {
        if (!"admin".equals(currentUser.getRole()) && !"moderator".equals(currentUser.getRole())) {
            throw new Exception("You are not allow to view all orders");
        }
        try {
            return orderService.getAllOrders();
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public List<Order> getOrders() throws Exception {
        try {
            return orderService.getOrders(currentUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Unable to get your orders");
        }
    }

    public void payOrder(int orderId) throws Exception {
        if (!"user".equals(currentUser.getRole())) {
            throw new Exception("You are not allow to pay an order");
        }
        if (!orderService.isUserAllowToPayOrder(orderId, currentUser.getUserId())) {
            throw new Exception("You are not allowed to pay an order");
        }

        try {
            orderService.payOrder(orderId, walletService.getUserWalletId(currentUser.getUserId()));
        } catch (Exception e) {
            if (e.getMessage().contains("Order price exceeds balance")) {
                throw new Exception("Order price exceeds balance");
            } else {
                throw new Exception("Unable to pay order");
            }
        }
    }

    public void updateOrderToDelivered(int orderId) throws Exception {
        if (!"user".equals(currentUser.getRole())) {
            throw new Exception("You are not allow to update an order");
        }
        if (!orderService.isUserAllowToDeliverUpdate(orderId, currentUser.getUserId())) {
            throw new Exception("You can't update this order");
        }

        try {
            orderService.updateOrderStatus("delivered", orderId, currentUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Unable to deliver order");
        }
    }

    public void rateProducts(int orderId, int productId, int rate, String comment) throws Exception {
        if (!"user".equals(currentUser.getRole())) {
            throw new Exception("You are not allow to rate");
        }
        if (!orderService.isOrderForUser(orderId, currentUser.getUserId())) {
            throw new Exception("You can't rate this order");
        }
        if (!orderService.isUserAllowToRateProduct(orderId, productId)) {
            throw new Exception("You can't rate this product");
        }

        if (rate <= 0 || rate > 5) {
            throw new Exception("Rate must be between 1 and 5");
        }

        if (comment != null && !comment.isEmpty()) {
            comment = currentUser.getName() + " (" + currentUser.getUserId() + "):\n    " + comment;
        }

        if (comment == null || comment.length() > 250) {
            throw new Exception("Comment is too long or null");
        }

        try {
            orderService.rateProduct(orderId, productId, rate, comment);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    public void settleWithSeller() throws Exception {
        if (!"seller".equals(currentUser.getRole())) {
            throw new RuntimeException("You are not allowed to settle");
        }
        int sellerWallet;
        try {
            sellerWallet = walletService.getUserWalletId(currentUser.getUserId());
        } catch (Exception e) {
            throw new Exception("unable to get your wallet id");
        }

        try {
            orderService.settleWithSeller(currentUser.getUserId(), sellerWallet);
        } catch (Exception e) {
            throw new Exception("We can't settle with you\nyou can send a request or try again later");
        }
    }

    public List<Order> getOrdersSeller() throws Exception {
        if (!"seller".equals(currentUser.getRole())) {
            throw new Exception("You are not allowed to get orders");
        }
        try {
            return orderService.getOrdersSeller(currentUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error while getting orders for seller");
        }
    }

    private Order getOrderById(int orderId) throws Exception {
        try {
            return orderService.getOrderById(orderId);
        } catch (Exception e) {
            throw new Exception("Order not found");
        }
    }

    public void setOrderDiscount(int orderId, int discountId) throws Exception {
        Order order = getOrderById(orderId);
        checkDiscountOrderValidity(order);

        if (discountId == 0) {
            setOrderSubscribedDiscount(order.getId(), order.getTotalPrice());
            return;
        }

        Discount discount;
        try {
            discount = discountService.getDiscountById(currentUser.getUserId(), discountId);
        } catch (Exception e) {
            throw new Exception("Discount not found");
        }
        checkDiscountValidity(discount);

        double discountAmount = -1;
        DecimalFormat decimalFormat = new DecimalFormat("#,###");

        if (discount.getMinOrderAmount() > 0 && order.getTotalPrice() < discount.getMinOrderAmount()) {
            throw new Exception("Order price is less than minimum, minimum amount: " + decimalFormat.format(discount.getMinOrderAmount()));
        }
        if (discount.getMaxOrderAmount() > 0 && order.getTotalPrice() > discount.getMaxOrderAmount()) {
            throw new Exception("Order price is larger than maximum, maximum amount: " + decimalFormat.format(discount.getMaxOrderAmount()));
        }

        if ("fixed".equals(discount.getDiscountType())) {
            discountAmount = discount.getDiscountValue();
        } else if ("percentage".equals(discount.getDiscountType())) {
            discountAmount = order.getTotalPrice() * (discount.getDiscountValue() / 100.0);
        }

        sendSetDiscountRequest(discountAmount, orderId, discountId);
    }

    private void sendSetDiscountRequest(double discountAmount, int orderId, int discountId) throws Exception {
        try {
            if (discountAmount < 0) {
                throw new Exception("Error while getting discount amount");
            }
            orderService.setOrderDiscount(orderId, discountId, discountAmount);
        } catch (Exception e) {
            throw new Exception("Unable to set order discount");
        }
    }

    private void setOrderSubscribedDiscount(int orderId, double orderAmount) throws Exception {
        if (!currentUser.isSubscribed()) {
            throw new Exception("You are not subscribed");
        }
        double discountAmount = orderAmount * (SUB_DISCOUNT /100.0);
        try {
            orderService.setOrderDiscountToSubscribed(orderId, discountAmount);
        } catch (Exception e) {
            throw new Exception("Unable to set order discount");
        }
    }

    public boolean isDiscountActive(Discount discount) {
        if (discount == null) {
            return false;
        }

        LocalDate now = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
        LocalDate expiryDate = discount.getExpiredAt().toLocalDateTime().toLocalDate();
        if (now.isAfter(expiryDate)) {
            return false;
        }
        return discount.getUsedCount() < discount.getMaxUses();
    }

    private void checkDiscountValidity(Discount discount) throws Exception {
        if (discount.getUserId() > 0 && discount.getUserId() != currentUser.getUserId()) {
            throw new Exception("You are not allowed to use this discount");
        }
        if (!isDiscountActive(discount)) {
            throw new Exception("Discount is not active");
        }
    }

    private void checkDiscountOrderValidity(Order order) throws Exception {
        if (order.getUserId() != currentUser.getUserId()) {
            throw new Exception("You are not allowed to change this order");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new Exception("Order is not pending");
        }
    }
}