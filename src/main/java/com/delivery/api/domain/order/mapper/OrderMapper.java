package com.delivery.api.domain.order.mapper;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.order.dto.response.OrderResponse;
import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.domain.order.entity.OrderItem;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "restaurant", source = "restaurant")
    @Mapping(target = "driver", source = "driver")
    @Mapping(target = "items", source = "items")
    OrderResponse toResponse(Order order);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "phone", source = "phone")
    OrderResponse.RestaurantSummary toRestaurantSummary(Restaurant restaurant);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", expression = "java(driver.getUser().getFullName())")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "currentLat", source = "currentLatitude")
    @Mapping(target = "currentLng", source = "currentLongitude")
    OrderResponse.DriverSummary toDriverSummary(Driver driver);

    @Mapping(target = "menuItemId", source = "menuItem.id")
    @Mapping(target = "menuItemName", source = "menuItem.name")
    @Mapping(target = "subtotal", expression = "java(item.getSubtotal())")
    OrderResponse.OrderItemResponse toItemResponse(OrderItem item);
}
