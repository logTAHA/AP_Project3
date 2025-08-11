package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.User;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.List;

public interface ModeratorRepository {
    List<User> getAllUsers() throws Exception;

    void changeBlockStatus(boolean setToBlocked, int userId) throws Exception;

    User getUserById(int userId) throws Exception;

    void changeAdminLimits(JSONObject limits, int targetId) throws Exception;

    void createAdmin(User user, String password) throws Exception;

    void createModerator(User user, String password) throws Exception;

    List<User> getSellers() throws Exception;

    List<Product> getAllSellerOrderProducts(int userId, LocalDate startAt) throws Exception;

    List<User> getUsers() throws Exception;

    List<Order> getAllUserOrders(int userId, LocalDate startAt) throws Exception;
}
