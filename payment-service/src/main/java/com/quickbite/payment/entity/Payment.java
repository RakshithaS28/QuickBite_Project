
package com.quickbite.payment.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "payments",
    uniqueConstraints = @UniqueConstraint(
        columnNames = "idempotencyKey"
    )
)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private double amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    private String transactionReference;

    private String paymentMethod;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Payment() {}

    public Payment(Long orderId, double amount, String key,
                   String paymentMethod, PaymentStatus status) {

        this.orderId = orderId;
        this.amount = amount;
        this.idempotencyKey = key;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.transactionReference = "QB-TXN-" + System.nanoTime();
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}
