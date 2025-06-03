package ir.ac.kntu.infrastructure.presentation.cli.filter;

import org.json.JSONObject;

import java.util.List;

public class ProductFilter {
    private String shop = null;
    private Integer minPrice = null;
    private Integer maxPrice = null;
    private boolean justExistsProduct = false;
    private List<String> categoryNames = null;
    private JSONObject categoryDetail = null;

    public String getShop() {
        return shop;
    }

    public void setShop(String shop) {
        this.shop = shop;
    }

    public Integer getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Integer minPrice) {
        this.minPrice = minPrice;
    }

    public Integer getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Integer maxPrice) {
        this.maxPrice = maxPrice;
    }

    public boolean isJustExistsProduct() {
        return justExistsProduct;
    }

    public void setJustExistsProduct(boolean justExistsProduct) {
        this.justExistsProduct = justExistsProduct;
    }

    public List<String> getCategoryNames() {
        return categoryNames;
    }

    public void setCategoryNames(List<String> categoryNames) {
        this.categoryNames = categoryNames;
    }

    public JSONObject getCategoryDetail() {
        return categoryDetail;
    }

    public void setCategoryDetail(JSONObject categoryDetail) {
        this.categoryDetail = categoryDetail;
    }
}
