package com.delivery.api.domain.menu.mapper;

import com.delivery.api.domain.menu.dto.response.MenuItemResponse;
import com.delivery.api.domain.menu.entity.MenuItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MenuMapper {

    @Mapping(target = "restaurantId", source = "restaurant.id")
    MenuItemResponse toResponse(MenuItem item);
}
