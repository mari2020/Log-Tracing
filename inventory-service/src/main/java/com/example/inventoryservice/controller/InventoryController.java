package com.example.inventoryservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);
    private final Random random = new Random();
    private final RestClient restClient;

    public InventoryController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://localhost:8082").build();
    }

    @GetMapping("/check")
    public String checkInventory() {
        logger.info("Received request to check inventory");
        simulateProcessing(50, 200);
        
        logger.info("Calling Payment Service...");
        String response = restClient.get()
                .uri("/api/payment/process")
                .retrieve()
                .body(String.class);
        logger.info("Payment Service Response: {}", response);

        logger.info("Inventory check completed: In Stock");
        return "In Stock";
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
