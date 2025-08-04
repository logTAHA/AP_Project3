package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.ModeratorService;
import ir.ac.kntu.domain.model.User;

import java.util.List;

public class ModeratorController {
    private static final ModeratorController instance = new ModeratorController();

    private ModeratorController() {}

    public static ModeratorController getInstance() {
        return instance;
    }

    private CurrentUser currUser = CurrentUser.getInstance();
    private ModeratorService moderatorSer = ModeratorService.getInstance();

    public List<User> getAllUsers() throws Exception {
        if (currUser == null || !"moderator".equals(currUser.getRole())) {
            throw new Exception("You are not moderator");
        }

        return moderatorSer.getAllUsers();
    }

    public boolean canModeratorChangeUserInfo(int targetId) {
        User target;
        try {
            target = moderatorSer.getUserById(targetId);
        } catch (Exception e) {
            System.out.println("\n\n1\n\n");
            return false;
        }

        if (!"moderator".equals(currUser.getRole()) || currUser.getModeratorLevel() == 0) {
            System.out.println("\n\n" + currUser.getRole() + " | " + currUser.getModeratorLevel() + "\n\n");
            return false;
        }

        // a > b means user 'a' is less important than user 'b'
        return !"moderator".equals(target.getRole()) ||
                (target.getModeratorLevel() != 0 && target.getModeratorLevel() > currUser.getModeratorLevel());
    }

    public void changeBlockStatus(boolean setToBlocked, int targetUserId) throws Exception {
        if (!canModeratorChangeUserInfo(targetUserId)) {
            throw new Exception("You are not allow to change block status of this user");
        }

        try {
            moderatorSer.changeBlockStatus(setToBlocked, targetUserId);
        } catch (Exception e) {
            throw new Exception("Error while changing block status of user " + targetUserId);
        }
    }
}
