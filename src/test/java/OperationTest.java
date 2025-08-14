import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.controller.DiscountController;
import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.application.controller.OrderController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OperationTest {
    private final ModeratorController moderatorCon = ModeratorController.getInstance();
    private final DiscountController discountCon = DiscountController.getInstance();
    private final OrderController orderCon = OrderController.getInstance();
    private final CurrentUser currentUser = CurrentUser.getInstance();

    @Test
    public void payOrderTest() {
        currentUser.setRole("user");
        assertThrows(Exception.class, () -> orderCon.payOrder(-5));
    }

    @Test
    public void getDiscountTest() {
        currentUser.setRole("user");
        assertDoesNotThrow(discountCon::getUserDiscounts);

        currentUser.setRole("seller");
        assertThrows(Exception.class, discountCon::getUserDiscounts);
    }

    @Test
    public void moderatorTest() {
        currentUser.setRole("moderator");
        assertThrows(Exception.class, () -> moderatorCon.createModerator(null, ""), "User is null, exception excepted");
    }
}
