
package com.quickbite.order.controller;

import com.quickbite.order.entity.*;
import com.quickbite.order.repository.OrderRepository;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger log =
            LoggerFactory.getLogger(OrderController.class);

    private final OrderRepository repo;
    private final RestClient client;

    public OrderController(
            OrderRepository repo,
            @LoadBalanced RestClient.Builder builder) {

        this.repo = repo;
        this.client = builder.build();
    }

    // Get all orders or orders belonging to a user
    @GetMapping
    public List<Order> myOrders(
            @RequestHeader(value = "X-User-Id", required = false)
            Long userId) {

        return userId == null
                ? repo.findAll()
                : repo.findByUserId(userId);
    }

    // Get order by ID
    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {

        return repo.findById(id).orElseThrow();
    }

    // Create order and process payment
    @PostMapping
    public ResponseEntity<Order> create(
            @RequestBody Order order,
            @RequestHeader(value = "X-User-Id", required = false)
            Long userId) {

        if (userId != null) {
            order.setUserId(userId);
        }

        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain items");
        }

        // Calculate total amount
        double total = order.getItems()
                .stream()
                .mapToDouble(i ->
                        i.getUnitPrice() * i.getQuantity())
                .sum();

        order.setTotalAmount(total);

        // Calculate demand score
        int hour = LocalTime.now().getHour();

        int peak = (hour >= 12 && hour <= 14)
                || (hour >= 19 && hour <= 21)
                ? 35 : 10;

        int itemLoad = order.getItems()
                .stream()
                .mapToInt(OrderItem::getQuantity)
                .sum() * 5;

        order.setDemandScore(
                Math.min(100, peak + itemLoad));

        // Estimate preparation time
        order.setEstimatedPrepMinutes(
                15 + order.getDemandScore() / 10);

        // Set initial order status
        order.setStatus(OrderStatus.PAYMENT_PENDING);

        // Save order
        Order saved = repo.save(order);

        // Generate idempotency key
        String key = "order-" + saved.getId();

        // Call Payment Service
        try {

            log.info("Initiating payment for order ID: {}",
                    saved.getId());

            client.post()
                    .uri("http://payment-service/api/payments")
                    .header("Idempotency-Key", key)
                    .body(Map.of(
                            "orderId", saved.getId(),
                            "amount", saved.getTotalAmount()
                    ))
                    .retrieve()
                    .toBodilessEntity();

            // Payment successful
            saved.setStatus(OrderStatus.PAID);
            saved = repo.save(saved);

            log.info("Payment successful for order ID: {}",
                    saved.getId());

        } catch (Exception e) {

            // Print actual error in console
            log.error(
                    "Payment failed for order ID: {}. Error: {}",
                    saved.getId(),
                    e.getMessage(),
                    e
            );

            // Keep order pending
            saved.setStatus(OrderStatus.PAYMENT_PENDING);
            saved = repo.save(saved);
        }

        return ResponseEntity.status(201).body(saved);
    }

    // Update order status
    @PatchMapping("/{id}/status")
    public Order status(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        Order o = repo.findById(id).orElseThrow();

        o.setStatus(status);

        return repo.save(o);
    }
}
