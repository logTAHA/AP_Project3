package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.domain.model.Order;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.domain.repository.ModeratorRepository;
import ir.ac.kntu.infrastructure.database.DbModeratorRepository;
import ir.ac.kntu.util.Calendar;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModeratorService {
    private static final ModeratorService instance = new ModeratorService();

    private ModeratorService() {}

    public static ModeratorService getInstance() {
        return instance;
    }

    private ModeratorRepository moderatorRep = DbModeratorRepository.getInstance();
    private WalletService walletService = WalletService.getInstance();
    private NotificationService notifService = NotificationService.getInstance();


    public List<User> getAllUsers() throws Exception {
        return moderatorRep.getAllUsers();
    }

    public User getUserById(int userId) throws Exception {
        return moderatorRep.getUserById(userId);
    }

    public void changeBlockStatus(boolean setToBlocked, int userId) throws Exception {
        moderatorRep.changeBlockStatus(setToBlocked, userId);
    }

    public void changeAdminLimits(JSONObject limits, int targetId) throws Exception {
        moderatorRep.changeAdminLimits(limits, targetId);
    }

    public void createAdmin(User user, String password) throws Exception {
        moderatorRep.createAdmin(user, password);
    }

    public void createModerator(User user, String password) throws Exception {
        moderatorRep.createModerator(user, password);
    }

    /// activities /////////////////////////////////////////////////////////////////
    public Map<User, List<Product>> getSellers(int month) throws Exception {
        LocalDate now = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
        LocalDate startFilter = null;
        if (month > 0) {
            startFilter = now.withDayOfMonth(1).minusMonths(month-1);
        }

        Map<User, List<Product>> map = new LinkedHashMap<>();
        List<User> users = moderatorRep.getSellers();
        for (User user : users) {
            map.put(user, moderatorRep.getAllSellerOrderProducts(user.getUserId(), startFilter));
        }
        return map;
    }

    public void rewardSeller(int userId, long amount, String message) throws Exception {
        int walletId= walletService.getUserWalletId(userId);

        walletService.transfer("platform_to_wallet", walletId, (double) amount, message);

        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setTitle("You have Received a Reward!");
        notif.setMessage(message);
        notif.setType("info");

        notifService.addNotification(notif);
    }

    public Map<User, List<Order>> getUsers(int month) throws Exception {
        LocalDate now = LocalDate.ofInstant(Calendar.now(), ZoneId.systemDefault());
        LocalDate startFilter = null;
        if (month > 0) {
            startFilter = now.withDayOfMonth(1).minusMonths(month-1);
        }

        Map<User, List<Order>> map = new LinkedHashMap<>();
        List<User> users = moderatorRep.getUsers();
        for (User user : users) {
            map.put(user, moderatorRep.getAllUserOrders(user.getUserId(), startFilter));
        }
        return map;
    }
}
