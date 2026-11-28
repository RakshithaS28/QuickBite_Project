package com.quickbite.restaurant.controller;

import com.quickbite.restaurant.entity.*;
import com.quickbite.restaurant.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantControllerTest {

    @Mock
    RestaurantRepository restaurantRepository;

    @Mock
    MenuItemRepository menuItemRepository;

    @InjectMocks
    RestaurantController controller;

    @Test
    void createRestaurantSuccessfully() {

        Restaurant restaurant =
                new Restaurant("QuickBite", "Bangalore", true);

        when(restaurantRepository.save(restaurant))
                .thenReturn(restaurant);

        var response = controller.createRestaurant(restaurant);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("QuickBite", response.getBody().getName());
    }

    @Test
    void getRestaurantSuccessfully() {

        Restaurant restaurant =
                new Restaurant("QuickBite", "Bangalore", true);

        when(restaurantRepository.findById(1L))
                .thenReturn(Optional.of(restaurant));

        var response = controller.getRestaurant(1L);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getRestaurantNotFound() {

        when(restaurantRepository.findById(99L))
                .thenReturn(Optional.empty());

        var response = controller.getRestaurant(99L);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void addMenuItemForExistingRestaurant() {

        Restaurant restaurant =
                new Restaurant("QuickBite", "Bangalore", true);

        MenuItem item = new MenuItem();
        item.setName("Paneer Wrap");

        when(restaurantRepository.findById(1L))
                .thenReturn(Optional.of(restaurant));

        when(menuItemRepository.save(any(MenuItem.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var response = controller.addMenuItem(1L, item);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("Paneer Wrap", response.getBody().getName());
        verify(menuItemRepository).save(item);
    }

    @Test
    void addMenuItemForMissingRestaurant() {

        when(restaurantRepository.findById(99L))
                .thenReturn(Optional.empty());

        var response = controller.addMenuItem(99L, new MenuItem());

        assertEquals(404, response.getStatusCode().value());
        verify(menuItemRepository, never()).save(any());
    }
}