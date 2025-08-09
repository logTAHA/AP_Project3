package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.domain.repository.NotificationRepository;
import ir.ac.kntu.infrastructure.database.DbNotificationRepository;

import java.util.List;

public class NotificationService {
    // Singleton
    private final static NotificationService instance = new NotificationService();

    private NotificationService() {}

    public static NotificationService getInstance() {
        return instance;
    }

    // -----------------------------------------------------------------------------------------

    private NotificationRepository notifRep = DbNotificationRepository.getInstance();

    public List<Notification> getUserNotifications(int userId) throws Exception {
        return notifRep.getUserNotifications(userId);
    }

    public void addNotification(Notification notification) throws Exception {
        notifRep.addNotification(notification);
    }
}
