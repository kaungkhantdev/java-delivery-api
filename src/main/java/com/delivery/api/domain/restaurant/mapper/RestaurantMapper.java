package com.delivery.api.domain.restaurant.mapper;

import com.delivery.api.domain.restaurant.dto.response.RestaurantResponse;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RestaurantMapper {

    @Mapping(target = "open", expression = "java(restaurant.isOpen())")
    @Mapping(target = "distanceKm", ignore = true)
    RestaurantResponse toResponse(Restaurant restaurant);
}
