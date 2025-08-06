package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.User;
import ir.ac.kntu.domain.repository.ModeratorRepository;
import ir.ac.kntu.infrastructure.database.DbModeratorRepository;
import org.json.JSONObject;

import java.util.List;

public class ModeratorService {
    private static final ModeratorService instance = new ModeratorService();

    private ModeratorService() {}

    public static ModeratorService getInstance() {
        return instance;
    }

    private ModeratorRepository moderatorRep = DbModeratorRepository.getInstance();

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
}
