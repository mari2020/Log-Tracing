package com.example.paymentservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    private final Random random = new Random();
    private final RestClient restClient;

    public PaymentController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://localhost:8083").build();
    }

    @GetMapping("/process")
    public String processPayment() {
        logger.info("Received request to process payment");
        simulateProcessing(50, 150);
        
        logger.info("Calling Shipping Service...");
        String response = restClient.get()
                .uri("/api/shipping/arrange")
                .retrieve()
                .body(String.class);
        logger.info("Shipping Service Response: {}", response);

        logger.info("Payment processed successfully");
        return "Payment Processed";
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
