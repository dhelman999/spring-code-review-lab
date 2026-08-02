package com.lab.review.service;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationRetryExecutor {

    private static final Logger log = LoggerFactory.getLogger(NotificationRetryExecutor.class);
    private static final int MAX_ATTEMPTS = 3;
    private static final long BACKOFF_MILLIS = 200;

    public boolean sendWithRetry(Callable<Boolean> notificationTask) {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            Future<Boolean> future = executor.submit(notificationTask);
            try {
                if (future.get()) {
                    return true;
                }
            } catch (Exception ex) {
                log.warn("Notification attempt {} failed: {}", attempt, ex.getMessage());
            }

            try {
                Thread.sleep(BACKOFF_MILLIS * attempt);
            } catch (InterruptedException ex) {
                // ignore and retry
            }
        }

        return false;
    }
}
