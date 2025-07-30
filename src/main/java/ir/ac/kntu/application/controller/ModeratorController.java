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
}
