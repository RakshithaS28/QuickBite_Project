package com.quickbite.order.controller;

import com.quickbite.order.entity.*;
import com.quickbite.order.repository.OrderRepository;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderControllerTest {

    @Test
    void getOrderNotFound() {

        OrderRepository repo = mock(OrderRepository.class);

        org.springframework.web.client.RestClient.Builder builder =
                mock(org.springframework.web.client.RestClient.Builder.class);

        when(builder.build()).thenReturn(
                mock(org.springframework.web.client.RestClient.class));

        OrderController controller = new OrderController(repo, builder);

        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class,
                () -> controller.get(99L));
    }

    @Test
    void createOrderRejectsEmptyItems() {

        OrderRepository repo = mock(OrderRepository.class);

        org.springframework.web.client.RestClient.Builder builder =
                mock(org.springframework.web.client.RestClient.Builder.class);

        when(builder.build()).thenReturn(
                mock(org.springframework.web.client.RestClient.class));

        OrderController controller = new OrderController(repo, builder);

        Order order = new Order();
        order.setItems(java.util.Collections.emptyList());

        assertThrows(IllegalArgumentException.class,
                () -> controller.create(order, 1L));

        verify(repo, never()).save(any());
    }

    @Test
    void getOrderSuccessfully() {

        OrderRepository repo = mock(OrderRepository.class);

        org.springframework.web.client.RestClient.Builder builder =
                mock(org.springframework.web.client.RestClient.Builder.class);

        when(builder.build()).thenReturn(
                mock(org.springframework.web.client.RestClient.class));

        OrderController controller = new OrderController(repo, builder);

        Order order = new Order();

        when(repo.findById(1L)).thenReturn(Optional.of(order));

        assertSame(order, controller.get(1L));
    }
}