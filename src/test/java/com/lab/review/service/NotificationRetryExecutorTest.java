package com.lab.review.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NotificationRetryExecutorTest {

    private final NotificationRetryExecutor notificationRetryExecutor = new NotificationRetryExecutor();

    @Test
    void succeedsOnFirstAttempt() {
        boolean result = notificationRetryExecutor.sendWithRetry(() -> true);

        assertTrue(result);
    }
}
