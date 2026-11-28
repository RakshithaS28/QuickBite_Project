
package com.quickbite.payment.controller;

import com.quickbite.payment.entity.*;
import com.quickbite.payment.repository.PaymentRepository;
import com.quickbite.payment.service.PaymentService;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {

    // Test 1: Successful payment
    @Test
    void paymentSuccessfullyCreated() {

        PaymentRepository repo = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repo);
        PaymentController controller = new PaymentController(service);

        Payment payment = new Payment(
                1L, 250.0, "key-1",
                "UPI", PaymentStatus.SUCCESS
        );

        when(repo.findByIdempotencyKey("key-1"))
                .thenReturn(Optional.empty());

        when(repo.save(any(Payment.class)))
                .thenReturn(payment);

        var response = controller.pay(
                java.util.Map.of(
                        "orderId", 1,
                        "amount", 250.0,
                        "paymentMethod", "UPI"
                ),
                "key-1"
        );

        assertEquals(201, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(PaymentStatus.SUCCESS,
                response.getBody().getStatus());
        assertEquals(250.0, response.getBody().getAmount());
    }


    // Test 2: Failed payment
    @Test
    void paymentFailed() {

        PaymentRepository repo = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repo);
        PaymentController controller = new PaymentController(service);

        Payment payment = new Payment(
                2L, 500.0, "key-2",
                "CARD", PaymentStatus.FAILED
        );

        when(repo.findByIdempotencyKey("key-2"))
                .thenReturn(Optional.empty());

        when(repo.save(any(Payment.class)))
                .thenReturn(payment);

        var response = controller.pay(
                java.util.Map.of(
                        "orderId", 2,
                        "amount", 500.0,
                        "paymentMethod", "CARD",
                        "simulateFailure", true
                ),
                "key-2"
        );

        assertEquals(402, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(PaymentStatus.FAILED,
                response.getBody().getStatus());
    }


    // Test 3: Retrieve payment successfully
    @Test
    void getPaymentByOrderSuccessfully() {

        PaymentRepository repo = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repo);
        PaymentController controller = new PaymentController(service);

        Payment payment = new Payment(
                1L, 250.0, "key-1",
                "UPI", PaymentStatus.SUCCESS
        );

        when(repo.findByOrderId(1L))
                .thenReturn(Optional.of(payment));

        Payment response = controller.byOrder(1L);

        assertNotNull(response);
        assertEquals(1L, response.getOrderId());
        assertEquals(250.0, response.getAmount());
        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
    }


    // Test 4: Payment not found
    @Test
    void getPaymentByOrderNotFound() {

        PaymentRepository repo = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repo);
        PaymentController controller = new PaymentController(service);

        when(repo.findByOrderId(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                java.util.NoSuchElementException.class,
                () -> controller.byOrder(99L)
        );
    }
}
