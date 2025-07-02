package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.domain.repository.NotificationRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DbNotificationRepository implements NotificationRepository {
    // Singleton
    private final static DbNotificationRepository instance = new DbNotificationRepository();

    private DbNotificationRepository() {}

    public static DbNotificationRepository getInstance() {
        return instance;
    }

    // -----------------------------------------------------------------------------------------

    @Override
    public List<Notification> getUserNotifications(int userId) throws Exception {
        String sql = "select * from notifications where user_id IS NULL OR user_id = ? ORDER BY created_at DESC";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement notif = conn.prepareStatement(sql);
        ){
            notif.setInt(1, userId);
            try (ResultSet result = notif.executeQuery()){
                List<Notification> notifications = new ArrayList<>();
                while (result.next()) {
                    Notification notification = new Notification();
                    notification.setId(result.getInt("id"));
                    notification.setUserId(result.getInt("user_id"));
                    notification.setTitle(result.getString("title"));
                    notification.setMessage(result.getString("message"));
                    notification.setType(result.getString("type"));
                    notification.setObjectId(result.getInt("object_id"));
                    notification.setCreatedAt(result.getTimestamp("created_at"));
                    notifications.add(notification);
                }
                return notifications;
            }
        }
    }
}
