package com.quickbite.order.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long restaurantId;

    private double totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private int demandScore;

    private int estimatedPrepMinutes;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public int getDemandScore() {
        return demandScore;
    }

    public int getEstimatedPrepMinutes() {
        return estimatedPrepMinutes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setId(Long v) {
        id = v;
    }

    public void setUserId(Long v) {
        userId = v;
    }

    public void setRestaurantId(Long v) {
        restaurantId = v;
    }

    public void setTotalAmount(double v) {
        totalAmount = v;
    }

    public void setStatus(OrderStatus v) {
        status = v;
    }

    public void setDemandScore(int v) {
        demandScore = v;
    }

    public void setEstimatedPrepMinutes(int v) {
        estimatedPrepMinutes = v;
    }

    public void setItems(List<OrderItem> v) {
        items = v;
    }
}