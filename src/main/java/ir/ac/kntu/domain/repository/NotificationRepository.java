package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Notification;

import java.util.List;

public interface NotificationRepository {
    List<Notification> getUserNotifications(int userId) throws Exception;

    void addNotification(Notification notification) throws Exception;
}
