package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.AddressService;
import ir.ac.kntu.application.service.OrderService;
import ir.ac.kntu.application.service.ProductService;
import ir.ac.kntu.application.service.WalletService;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;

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
    private CurrentUser currentUser = CurrentUser.getInstance();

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
            throw new Exception("Unable to submit order");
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
            throw new Exception("Unable to submit order");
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
        return isInSameCity ? sendPrice / 3 : sendPrice;
    }

    public List<Order> getAllOrders() throws Exception {
        if (!"admin".equals(currentUser.getRole())) {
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
            throw new Exception("Error while getting orders");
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

    public void rateProducts(int orderId, int productId, int rate) throws Exception {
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

        try {
            orderService.rateProduct(orderId, productId, rate);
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
            throw new Exception(e);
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
}