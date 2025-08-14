package ir.ac.kntu.util;

import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.filter.ProductFilter;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Filter {
    public static void filterProducts(List<ProductDtoUser> allProducts, ProductFilter productFilter) {
        if (productFilter == null) {
            return;
        }
        List<ProductDtoUser> willDelete = new ArrayList<>();
        for (ProductDtoUser p : allProducts) {
            if (!firstCheckFilter(p,productFilter) || !secondCheckFilter(p,productFilter.getCategoryDetail())) {
                willDelete.add(p);
            }
        }
        allProducts.removeAll(willDelete);
    }

    private static boolean firstCheckFilter(ProductDtoUser product, ProductFilter productFilter) {
        if (productFilter.getMinPrice() != null && product.getPrice() < productFilter.getMinPrice()) {
            return false;
        }
        if (productFilter.getMaxPrice() != null && product.getPrice() > productFilter.getMaxPrice()) {
            return false;
        }
        if (product.getShopName() == null || (productFilter.getShop() != null && !product.getShopName().equalsIgnoreCase(productFilter.getShop()))) {
            return false;
        }
        if (productFilter.getCategoryNames() != null && !productFilter.getCategoryNames().contains(product.getCategory().getName())) {
            return false;
        }

        if (productFilter.getMinRate() != null && productFilter.getMinRate() > product.getAverageRate()) {
            return false;
        }
        if (productFilter.getMaxRate() != null && productFilter.getMaxRate() < product.getAverageRate()) {
            return false;
        }

        return !productFilter.isJustExistsProduct() || !product.isOutOfStock();
    }

    private static boolean secondCheckFilter(ProductDtoUser product, JSONObject sourceDetail) {
        if (sourceDetail != null && sourceDetail.keySet().stream()
                .anyMatch(key -> sourceDetail.get(key) != null && !sourceDetail.get(key).toString().isBlank())) {

            JSONObject productDetail = product.getCategory().getDetail();
            if (productDetail == null) {
                return false;
            }
            for (String key : sourceDetail.keySet()) {
                Object val = sourceDetail.get(key);
                if (val == null || val.toString().isBlank()) {
                    continue; // user didn't enter this detail, so skip it
                }
                if (!productDetail.has(key)) {
                    return false;
                }
                String value1 = val.toString();
                String value2 = productDetail.get(key).toString();
                if (!value1.equals(value2)) {
                    return false;
                }
            }
        }
        return true;
    }
}
