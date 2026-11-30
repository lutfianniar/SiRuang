package service;

import javafx.application.Platform;

public class StatusUpdaterTask implements Runnable {
    private final JadwalManager manager;
    private final Runnable onStatusUpdatedCallback;
    private volatile boolean running = true;

    public StatusUpdaterTask(JadwalManager manager, Runnable onStatusUpdatedCallback) {
        this.manager = manager;
        this.onStatusUpdatedCallback = onStatusUpdatedCallback;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(5000);
                if (!running) {
                    break;
                }
                boolean adaPerubahan = manager.perbaruiStatusOtomatis();
                if (adaPerubahan && running && onStatusUpdatedCallback != null) {
                    Platform.runLater(onStatusUpdatedCallback);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stopTask() {
        this.running = false;
    }
}
