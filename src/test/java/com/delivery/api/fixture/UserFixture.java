package com.delivery.api.fixture;

import com.delivery.api.domain.user.entity.Role;
import com.delivery.api.domain.user.entity.User;

import java.util.UUID;

public class UserFixture {

    public static User aCustomer() {
        return User.builder()
                .id(UUID.randomUUID())
                .email("customer@example.com")
                .password("$2a$10$hashed")
                .firstName("Som")
                .lastName("Chai")
                .phone("+66812345678")
                .role(Role.CUSTOMER)
                .defaultAddress("123 Sukhumvit Rd, Bangkok")
                .defaultAddressLat(13.7563)
                .defaultAddressLng(100.5018)
                .active(true)
                .build();
    }

    public static User aDriver() {
        return User.builder()
                .id(UUID.randomUUID())
                .email("driver@example.com")
                .password("$2a$10$hashed")
                .firstName("Lek")
                .lastName("Rider")
                .phone("+66898765432")
                .role(Role.DRIVER)
                .active(true)
                .build();
    }

    public static User aRestaurantOwner() {
        return User.builder()
                .id(UUID.randomUUID())
                .email("owner@example.com")
                .password("$2a$10$hashed")
                .firstName("Nong")
                .lastName("Owner")
                .phone("+66891111111")
                .role(Role.RESTAURANT_OWNER)
                .active(true)
                .build();
    }
}
