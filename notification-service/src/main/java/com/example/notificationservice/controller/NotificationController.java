package com.example.notificationservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    private final Random random = new Random();

    @GetMapping("/send")
    public String sendNotification() {
        logger.info("Received request to send notification");
        simulateProcessing(20, 100);
        logger.info("Notification sent successfully");
        return "Notification Sent";
    }

    private void simulateProcessing(int minMs, int maxMs) {
        try {
            int delay = random.nextInt(maxMs - minMs + 1) + minMs;
            TimeUnit.MILLISECONDS.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
