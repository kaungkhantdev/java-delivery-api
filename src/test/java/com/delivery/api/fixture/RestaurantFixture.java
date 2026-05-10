package com.delivery.api.fixture;

import com.delivery.api.domain.menu.entity.MenuItem;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.restaurant.entity.RestaurantStatus;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

public class RestaurantFixture {

    public static Restaurant anActiveRestaurant() {
        return Restaurant.builder()
                .id(UUID.randomUUID())
                .owner(UserFixture.aRestaurantOwner())
                .name("Som Tum Paradise")
                .description("Authentic Thai street food")
                .address("456 Silom Rd, Bangkok")
                .latitude(13.7274)
                .longitude(100.5352)
                .phone("+66222222222")
                .cuisineType("Thai")
                .minimumOrderAmount(new BigDecimal("50.00"))
                .openTime(LocalTime.of(8, 0))
                .closeTime(LocalTime.of(22, 0))
                .status(RestaurantStatus.ACTIVE)
                .rating(4.5)
                .totalRatings(120)
                .build();
    }

    public static MenuItem aMenuItem(Restaurant restaurant) {
        return MenuItem.builder()
                .id(UUID.randomUUID())
                .restaurant(restaurant)
                .name("Som Tum Thai")
                .description("Classic green papaya salad")
                .price(new BigDecimal("65.00"))
                .category("Main")
                .available(true)
                .prepTimeMinutes(10)
                .build();
    }

    public static MenuItem anUnavailableMenuItem(Restaurant restaurant) {
        return MenuItem.builder()
                .id(UUID.randomUUID())
                .restaurant(restaurant)
                .name("Sold Out Dish")
                .price(new BigDecimal("80.00"))
                .available(false)
                .build();
    }
}
