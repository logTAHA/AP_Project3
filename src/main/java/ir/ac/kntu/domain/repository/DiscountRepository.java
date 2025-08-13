package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Discount;

import java.util.List;

public interface DiscountRepository {
    List<Discount> getUserDiscounts(int userId) throws Exception;

    Discount getDiscountById(int userId, int discountId) throws Exception;

    boolean isUserUsedDiscount(int userId, int discountId) throws Exception;

    int addDiscount(Discount discount) throws Exception;
}
