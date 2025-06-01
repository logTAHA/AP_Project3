package ir.ac.kntu.domain.model.dto.user;

import ir.ac.kntu.domain.model.Category;

import java.sql.Timestamp;
import java.time.LocalDate;

public class ProductDtoUser {
    private String sellerUsername = "null";
    private String shopName = "null";
    private Integer productId = null;
    private String name = "null";
    private String description = "null";
    private int price = 0;
    private int stock = 0;
    private Category category;
    private int totalPurchased = 0;
    private double searchScore = 0;
    private double weightFactor = 1;
    private LocalDate createDate = null;
    private boolean isOutOfStock = false;
    private int countInUserCart = 0;
    Integer userRate = null;
    Float averageRate = null;
    int rateCount = 0;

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

    public int getPrice() {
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

    public void setProduct(int productId, String shopName, String sellerUsername, String name, String description, int price, int stock, int totalPurchased
            , double weightFactor, Timestamp createDate, Category category, int countInUserCart, Integer userRate, Float averageRate, int rateCount) {
        this.productId = productId;
        this.shopName = shopName;
        this.sellerUsername = sellerUsername;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.weightFactor = weightFactor;
        this.createDate = createDate.toLocalDateTime().toLocalDate();
        if (stock == 0) {
            isOutOfStock = true;
        }
        this.totalPurchased = totalPurchased;
        this.category = category;
        this.countInUserCart = countInUserCart;
        this.userRate = userRate;
        this.averageRate = averageRate;
        this.rateCount = rateCount;
    }
}
