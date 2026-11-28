
package com.quickbite.payment.controller;

import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.entity.PaymentStatus;
import com.quickbite.payment.service.PaymentService;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    // Process payment
    @PostMapping
    public ResponseEntity<Payment> pay(
            @RequestBody Map<String, Object> body,
            @RequestHeader("Idempotency-Key") String key) {

        Long orderId = Long.valueOf(
                body.get("orderId").toString());

        double amount = Double.parseDouble(
                body.get("amount").toString());

        String paymentMethod = body.containsKey("paymentMethod")
                ? body.get("paymentMethod").toString()
                : "SIMULATED";

        boolean simulateFailure =
                Boolean.TRUE.equals(body.get("simulateFailure"));

        Payment payment = service.processPayment(
                orderId,
                amount,
                key,
                paymentMethod,
                simulateFailure
        );

        if (payment.getStatus() == PaymentStatus.FAILED) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                    .body(payment);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(payment);
    }

    // Get payment by order ID
    @GetMapping("/order/{orderId}")
    public Payment byOrder(@PathVariable Long orderId) {
        return service.getPaymentByOrder(orderId);
    }
}
