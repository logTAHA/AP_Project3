package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.NotificationService;
import ir.ac.kntu.domain.model.Notification;

import java.util.List;

public class NotificationController {
    // Singleton
    private final static NotificationController instance = new NotificationController();

    private NotificationController() {}

    public static NotificationController getInstance() {
        return instance;
    }

    // -----------------------------------------------------------------------------------------

    private NotificationService notifSer = NotificationService.getInstance();
    private CurrentUser currentUser = CurrentUser.getInstance();

    public List<Notification> getUserNotifications() throws Exception {
        return notifSer.getUserNotifications(currentUser.getUserId());
    }
}
