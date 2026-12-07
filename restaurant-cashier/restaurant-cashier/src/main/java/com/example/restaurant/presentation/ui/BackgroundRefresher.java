package com.example.restaurant.presentation.ui;


public class BackgroundRefresher implements Runnable {
    private final long intervalMillis;
    private final Runnable action;
    private volatile boolean running = true;

    public BackgroundRefresher(long intervalMillis, Runnable action) {
        this.intervalMillis = intervalMillis;
        this.action = action;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            action.run();
        }
    }
}
