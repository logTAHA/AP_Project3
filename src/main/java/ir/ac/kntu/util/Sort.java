package ir.ac.kntu.util;

import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;

import java.util.Comparator;
import java.util.List;

public class Sort {
    public static void sortProducts(List<ProductDtoUser> allProducts, String sortBy) {
        // if mostRelevant isOutOfStock not important
        if ("mostRelevant".equals(sortBy)) {
            Comparator<ProductDtoUser> comparator = Comparator.comparing(ProductDtoUser::getSearchScore, Comparator.reverseOrder());
            allProducts.sort(comparator);
            return;
        }

        // sortBy: "priceLTH", "priceHTL", "mostPurchased", "mostRecent"       LTH->Low To High & HTL->High To Low
        Comparator<ProductDtoUser> comparator = Comparator.comparing(ProductDtoUser::isOutOfStock, Comparator.naturalOrder()); // sort allProducts, first: not outOfBox (false < true)
        comparator = switch (sortBy) { // enhanced switch
            case "priceLTH" -> comparator.thenComparing(ProductDtoUser::getPrice, Comparator.naturalOrder());
            case "priceHTL" -> comparator.thenComparing(ProductDtoUser::getPrice, Comparator.reverseOrder());
            case "mostPurchased" ->
                    comparator.thenComparing(ProductDtoUser::getTotalPurchased, Comparator.reverseOrder());
            case "mostRecent" -> comparator.thenComparing(ProductDtoUser::getCreateDate, Comparator.reverseOrder());
            default -> comparator;
        };
        comparator = comparator.thenComparing(ProductDtoUser::getWeightFactor, Comparator.reverseOrder()); // sort by weightFactor higher is better (we reversed it)
        allProducts.sort(comparator);
    }
}
