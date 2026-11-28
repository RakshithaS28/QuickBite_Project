
package com.quickbite.payment.service;

import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.entity.PaymentStatus;
import com.quickbite.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) {
        this.repo = repo;
    }

    public Payment processPayment(
            Long orderId,
            double amount,
            String key,
            String paymentMethod,
            boolean simulateFailure) {

        // Check duplicate transaction
        Optional<Payment> existing =
                repo.findByIdempotencyKey(key);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Validate payment details
        if (orderId == null || amount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order ID or payment amount");
        }

        // Simulate payment processing
        PaymentStatus status = simulateFailure
                ? PaymentStatus.FAILED
                : PaymentStatus.SUCCESS;

        // Create transaction
        Payment payment = new Payment(
                orderId,
                amount,
                key,
                paymentMethod,
                status
        );

        // Save transaction
        return repo.save(payment);
    }

    // Retrieve payment by order ID
    public Payment getPaymentByOrder(Long orderId) {

        return repo.findByOrderId(orderId)
                .orElseThrow(() ->
                    new java.util.NoSuchElementException(
                        "Payment not found for order: " + orderId
                    )
                );
    }
}
