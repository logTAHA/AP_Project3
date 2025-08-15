package ir.ac.kntu.domain.model.dto.user;

import ir.ac.kntu.domain.model.Category;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

public class ProductDtoUser {
    private String sellerUsername = "null";
    private String shopName = "null";
    private Integer productId = null;
    private String name = "null";
    private String description = "null";
    private long price = 0;
    private int stock = 0;
    private int addressId = -1;
    private Category category;
    private int totalPurchased = 0;
    private double searchScore = 0;
    private double weightFactor = 1;
    private LocalDate createDate = null;
    private boolean isOutOfStock = false;
    private int countInUserCart = 0;
    private Integer userRate = null;
    private Float averageRate = null;
    private int rateCount = 0;
    private List<String> comments;

    public void setSellerUsername(String sellerUsername) {
        this.sellerUsername = sellerUsername;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setTotalPurchased(int totalPurchased) {
        this.totalPurchased = totalPurchased;
    }

    public void setWeightFactor(double weightFactor) {
        this.weightFactor = weightFactor;
    }

    public void setCreateDate(LocalDate createDate) {
        this.createDate = createDate;
    }

    public void setOutOfStock(boolean outOfStock) {
        isOutOfStock = outOfStock;
    }

    public void setCountInUserCart(int countInUserCart) {
        this.countInUserCart = countInUserCart;
    }

    public void setUserRate(Integer userRate) {
        this.userRate = userRate;
    }

    public void setAverageRate(Float averageRate) {
        this.averageRate = averageRate;
    }

    public void setRateCount(int rateCount) {
        this.rateCount = rateCount;
    }

    public String getShopName() {
        return shopName;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }

    public String getName() {
        return name;
    }

    public Integer getId() {
        return productId;
    }

    public String getDescription() {
        return description;
    }

    public long getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public int getTotalPurchased() {
        return totalPurchased;
    }

    public double getWeightFactor() {
        return weightFactor;
    }

    public LocalDate getCreateDate() {
        return createDate;
    }

    public void setSearchScore(double searchScore) {
        this.searchScore = searchScore;
    }

    public double getSearchScore() {
        return searchScore;
    }

    public boolean isOutOfStock() {
        return isOutOfStock;
    }

    public Category getCategory() {
        return category;
    }

    public int getCountInUserCart() {
        return countInUserCart;
    }

    public Float getAverageRate() {
        return averageRate;
    }

    public int getRateCount() {
        return rateCount;
    }

    public Integer getUserRate() {
        return userRate;
    }

    public List<String> getComments() {
        return comments;
    }

    public void setComments(List<String> comments) {
        this.comments = comments;
    }

    public void setProductPartOne(int productId, String shopName, String sellerUsername, String name) {
        this.productId = productId;
        this.shopName = shopName;
        this.sellerUsername = sellerUsername;
        this.name = name;
    }

    public void setProductPartTwo(long price, int stock, double weightFactor, Timestamp createDate) {
        this.price = price;
        this.stock = stock;
        this.weightFactor = weightFactor;
        this.createDate = createDate.toLocalDateTime().toLocalDate();
        if (stock == 0) {
            isOutOfStock = true;
        }
    }

    public void setProductPartThree(int totalPurchased, Category category, int countInUserCart, String description) {
        this.totalPurchased = totalPurchased;
        this.category = category;
        this.countInUserCart = countInUserCart;
        this.description = description;
    }

    public void setProductPartFour(Integer userRate, Float averageRate, int rateCount, List<String> comments) {
        this.userRate = userRate;
        this.averageRate = averageRate;
        this.rateCount = rateCount;
        this.comments = comments;
    }
}
