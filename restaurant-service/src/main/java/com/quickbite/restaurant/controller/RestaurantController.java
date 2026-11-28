package com.quickbite.restaurant.controller;

import com.quickbite.restaurant.entity.MenuItem;
import com.quickbite.restaurant.entity.Restaurant;
import com.quickbite.restaurant.repository.MenuItemRepository;
import com.quickbite.restaurant.repository.RestaurantRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public RestaurantController(
            RestaurantRepository restaurantRepository,
            MenuItemRepository menuItemRepository) {

        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // =========================
    // GET ALL RESTAURANTS
    // =========================

    @GetMapping
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    // =========================
    // GET RESTAURANT BY ID
    // =========================

    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurant(@PathVariable Long id) {

        return restaurantRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // CREATE RESTAURANT
    // =========================

    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(
            @Valid @RequestBody Restaurant restaurant) {

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedRestaurant);
    }

    // =========================
    // UPDATE RESTAURANT
    // =========================

    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody Restaurant input) {

        return restaurantRepository.findById(id)
                .map(restaurant -> {

                    restaurant.setName(input.getName());
                    restaurant.setLocation(input.getLocation());
                    restaurant.setActive(input.isActive());

                    Restaurant updated =
                            restaurantRepository.save(restaurant);

                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // DELETE RESTAURANT
    // =========================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(
            @PathVariable Long id) {

        if (!restaurantRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        restaurantRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // =========================
    // GET RESTAURANT MENU
    // =========================

    @GetMapping("/{id}/menu")
    public ResponseEntity<List<MenuItem>> getRestaurantMenu(
            @PathVariable Long id) {

        if (!restaurantRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        List<MenuItem> menu =
                menuItemRepository
                        .findByRestaurantRestaurantId(id);

        return ResponseEntity.ok(menu);
    }

    // =========================
    // ADD MENU ITEM
    // =========================

    @PostMapping("/{id}/menu")
    public ResponseEntity<MenuItem> addMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItem menuItem) {

        Restaurant restaurant =
                restaurantRepository.findById(id).orElse(null);

        if (restaurant == null) {
            return ResponseEntity.notFound().build();
        }

        menuItem.setRestaurant(restaurant);

        MenuItem saved =
                menuItemRepository.save(menuItem);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // =========================
    // UPDATE MENU ITEM
    // =========================

    @PutMapping("/menu/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItem input) {

        return menuItemRepository.findById(id)
                .map(menuItem -> {

                    menuItem.setName(input.getName());
                    menuItem.setDescription(input.getDescription());
                    menuItem.setPrice(input.getPrice());
                    menuItem.setAvailable(input.isAvailable());

                    MenuItem updated =
                            menuItemRepository.save(menuItem);

                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // DELETE MENU ITEM
    // =========================

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable Long id) {

        if (!menuItemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        menuItemRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}