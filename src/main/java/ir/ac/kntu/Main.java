package ir.ac.kntu;

import ir.ac.kntu.application.service.scheduler.ScheduledTask;
import ir.ac.kntu.infrastructure.presentation.Display;

public class Main extends Thread {
/* previous main class
    public static void main(String[] args) {
        // main thread
        Display display = new Display();

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        ScheduledTask notifier = new ScheduledTask();

        scheduler.scheduleAtFixedRate(notifier::pendingRequestNotifier, 0, 10, TimeUnit.SECONDS);

        display.runCLI(); // Start the command line interface

        scheduler.shutdown();
    }
*/
    public static void main(String[] args) {
        // main thread
        Display display = new Display();
        ScheduledTask scheduledTask = new ScheduledTask();

        Thread thread = new Thread(() -> {
            while (true) {
                scheduledTask.pendingRequestNotifier();
                try {
                    Thread.sleep(10_000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        thread.start();
        display.runCLI(); // Start the command line interface

        thread.interrupt();
    }
}