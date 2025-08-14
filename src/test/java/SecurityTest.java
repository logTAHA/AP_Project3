import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.controller.DiscountController;
import ir.ac.kntu.application.controller.ModeratorController;
import ir.ac.kntu.application.controller.OrderController;
import ir.ac.kntu.domain.model.Notification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityTest {
    private final ModeratorController moderatorCon = ModeratorController.getInstance();
    private final DiscountController discountCon = DiscountController.getInstance();
    private final OrderController orderCon = OrderController.getInstance();
    private final CurrentUser currentUser = CurrentUser.getInstance();

    @Test
    public void accessTests() {
        currentUser.setRole("user");

        Exception exp = assertThrows(Exception.class, () -> moderatorCon.addGeneralMessage(new Notification()));
        assertTrue(exp.getMessage().toLowerCase().contains("you are not moderator"));

        currentUser.setRole("admin");
        exp = assertThrows(Exception.class, () -> moderatorCon.changeAdminLimits("", 0));
        System.out.println("\n\n\t" + exp.getMessage() + "\n\n");
        assertTrue(exp.getMessage().toLowerCase().contains("you are not moderator"));

        exp = assertThrows(Exception.class, discountCon::getUserDiscounts);
        assertTrue(exp.getMessage().toLowerCase().contains("you are not user"));

        exp = assertThrows(Exception.class, orderCon::getOrdersSeller);
        assertTrue(exp.getMessage().contains("You are not allowed to get orders"));
    }

    @Test
    public void nullTests() {
        currentUser.setRole("moderator");
        Exception exp = assertThrows(Exception.class, () -> moderatorCon.changeAdminLimits(null, 0));
        assertTrue(exp.getMessage().toLowerCase().contains("is null"));

        assertFalse(orderCon.isDiscountActive(null), "discount must be null");
    }
}
