package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.domain.repository.SubscribeRepository;
import ir.ac.kntu.infrastructure.database.DbSubscribeRepository;

public class SubscribeService {
    private static final SubscribeService instance = new SubscribeService();

    private SubscribeService() {}

    public static SubscribeService getInstance() {
        return instance;
    }

    private SubscribeRepository subRep = DbSubscribeRepository.getInstance();
    private NotificationService notifSer = NotificationService.getInstance();

    public void subscribe(int userId, double amount, int walletId, int month) throws Exception {
        subRep.subscribe(userId, amount, walletId, month);

        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setTitle("You Subscribed");
        notif.setMessage("You subscribed successfully\nfor " + month + " months");
        notif.setType("info");
        notifSer.addNotification(notif);
    }

    public void moderatorSubscribeUser(int userId, int month) throws Exception {
        subRep.moderatorSubscribeUser(userId, month);
    }
}



