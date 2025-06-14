package ir.ac.kntu.domain.model;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

public class Order {
    private int orderId;
    private int userId;
    private Map<Product, Integer> products;
    private long totalPrice;
    private long sendPrice;
    private String status;
    private Address address;
    private String buyerName;
    private String buyerEmail;
    private List<OrderHistory> histories;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Discount discount = null;
    private double discountAmount = 0.0;

    public int getId() {
        return orderId;
    }

    public void setId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Map<Product, Integer> getProducts() {
        return products;
    }

    public void setProducts(Map<Product, Integer> products) {
        this.products = products;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public List<OrderHistory> getHistories() {
        return histories;
    }

    public void setHistories(List<OrderHistory> histories) {
        this.histories = histories;
    }

    public long getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(long totalPrice) {
        this.totalPrice = totalPrice;
    }

    public long getSendPrice() {
        return sendPrice;
    }

    public void setSendPrice(long sendPrice) {
        this.sendPrice = sendPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public void setBuyerEmail(String buyerEmail) {
        this.buyerEmail = buyerEmail;
    }

    public Discount getDiscount() {
        return discount;
    }

    public void setDiscount(Discount discount) {
        this.discount = discount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }
}
