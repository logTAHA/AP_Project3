package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.DiscountService;
import ir.ac.kntu.domain.model.Discount;

import java.util.List;

public class DiscountController {
    private final static DiscountController instance = new DiscountController();
    private DiscountController() {}
    public static DiscountController getInstance() {
        return instance;
    }

    private final CurrentUser currentUser = CurrentUser.getInstance();
    private final DiscountService discSer = DiscountService.getInstance();

    public List<Discount> getUserDiscounts() throws Exception {
        if (!"user".equals(currentUser.getRole())) {
            throw new Exception("You are not user");
        }
        try {
            return discSer.getDiscounts(currentUser.getUserId());
        } catch (Exception e) {
            throw new Exception("it will be deleted after debug: " + e.getMessage());
        }
    }
}
