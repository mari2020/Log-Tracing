package com.example.shippingservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {

    private static final Logger logger = LoggerFactory.getLogger(ShippingController.class);
    private final Random random = new Random();
    private final RestClient restClient;

    public ShippingController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://localhost:8084").build();
    }

    @GetMapping("/arrange")
    public String arrangeShipping() {
        logger.info("Received request to arrange shipping");
        simulateProcessing(100, 300);
        
        logger.info("Calling Notification Service...");
        String response = restClient.get()
                .uri("/api/notification/send")
                .retrieve()
                .body(String.class);
        logger.info("Notification Service Response: {}", response);

        logger.info("Shipping arranged successfully");
        return "Shipping Arranged";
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
