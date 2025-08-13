package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Discount;
import ir.ac.kntu.domain.repository.DiscountRepository;
import ir.ac.kntu.infrastructure.database.DbDiscountRepository;

import java.util.List;

public class DiscountService {
    private final static DiscountService instance = new DiscountService();
    private DiscountService() {}
    public static DiscountService getInstance() {
        return instance;
    }

    private final DiscountRepository discRep = DbDiscountRepository.getInstance();

    public List<Discount> getDiscounts(int userId) throws Exception {
        return discRep.getUserDiscounts(userId);
    }

    public Discount getDiscountById(int userId, int discountId) throws Exception {
        return discRep.getDiscountById(userId, discountId);
    }

    public int addDiscount(Discount discount) throws Exception {
        return discRep.addDiscount(discount);
    }
}
