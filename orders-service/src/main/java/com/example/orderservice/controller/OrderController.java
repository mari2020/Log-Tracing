package com.example.orderservice.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private final Random random = new Random();
    private final Counter orderCreatedCounter;
    private final RestClient restClient;

    public OrderController(MeterRegistry registry, RestClient.Builder restClientBuilder) {
        this.orderCreatedCounter = Counter.builder("orders.created.count")
                .description("Number of orders created")
                .register(registry);
        this.restClient = restClientBuilder.baseUrl("http://localhost:8081").build();
    }

    @PostMapping
    public String createOrder() {
        logger.info("Received request to create order");
        
        // Call Inventory Service
        logger.info("Calling Inventory Service...");
        String inventoryResponse = restClient.get()
                .uri("/api/inventory/check")
                .retrieve()
                .body(String.class);
        logger.info("Inventory Service Response: {}", inventoryResponse);

        simulateProcessing(100, 500);
        orderCreatedCounter.increment();
        logger.info("Order created successfully");
        return "order-created";
    }

    @GetMapping("/{orderId}")
    public String getOrder(@PathVariable String orderId) {
        logger.info("Received request to get order: {}", orderId);
        
        if ("error".equals(orderId)) {
            logger.error("Simulating error for orderId: {}", orderId);
            throw new RuntimeException("Simulated error for orderId: " + orderId);
        }

        simulateProcessing(50, 200);
        logger.info("Returning order details for: {}", orderId);
        return "order-" + orderId;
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
