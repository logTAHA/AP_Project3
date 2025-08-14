package ir.ac.kntu.application.service.scheduler;

import ir.ac.kntu.application.service.NotificationService;
import ir.ac.kntu.application.service.RequestService;
import ir.ac.kntu.domain.model.Notification;
import ir.ac.kntu.domain.model.Request;

import java.time.Instant;
import java.util.List;

public class ScheduledTask {
    private final RequestService requestSer = RequestService.getInstance();
    private final NotificationService notifSer = NotificationService.getInstance();
    private final long TIME_TO_NOTIF_REQ = 1000*300; // 5 min

    public void pendingRequestNotifier() {
        List<Request> requests;
        try {
            requests = requestSer.getAllRequests();
        } catch (Exception e) {
            System.out.println("\n\tError while doing '" + this.getClass() + "' task: " + e.getMessage());
            return;
        }

        Notification notif = new Notification();
        notif.setTitle("Got your request and Will Reply Soon");
        notif.setMessage("""
                We have received your request and will provide a response shortly.
                Thank you for your patience and understanding.
                """);
        notif.setType("review_request");


        for (Request request : requests) {
            if ("pending".equals(request.getStatus()) && Instant.now().toEpochMilli() > request.getCreateTime().getTime() + TIME_TO_NOTIF_REQ) {
                notif.setUserId(request.getUserId());
                notif.setObjectId(request.getId());
                try {
                    requestSer.updateToPreResponseSent(request.getId());
                    notifSer.addNotification(notif);
                } catch (Exception e) {
                    System.out.println("Error while sending Notification & Update request status: " + e.getMessage());
                }
            }
        }
    }
}
