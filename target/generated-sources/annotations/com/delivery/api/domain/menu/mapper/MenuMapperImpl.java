package com.delivery.api.domain.menu.mapper;

import com.delivery.api.domain.menu.dto.response.MenuItemResponse;
import com.delivery.api.domain.menu.entity.MenuItem;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-10T08:21:45+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class MenuMapperImpl implements MenuMapper {

    @Override
    public MenuItemResponse toResponse(MenuItem item) {
        if ( item == null ) {
            return null;
        }

        MenuItemResponse.MenuItemResponseBuilder menuItemResponse = MenuItemResponse.builder();

        menuItemResponse.restaurantId( itemRestaurantId( item ) );
        menuItemResponse.id( item.getId() );
        menuItemResponse.name( item.getName() );
        menuItemResponse.description( item.getDescription() );
        menuItemResponse.price( item.getPrice() );
        menuItemResponse.imageUrl( item.getImageUrl() );
        menuItemResponse.category( item.getCategory() );
        menuItemResponse.available( item.isAvailable() );
        menuItemResponse.prepTimeMinutes( item.getPrepTimeMinutes() );

        return menuItemResponse.build();
    }

    private UUID itemRestaurantId(MenuItem menuItem) {
        if ( menuItem == null ) {
            return null;
        }
        Restaurant restaurant = menuItem.getRestaurant();
        if ( restaurant == null ) {
            return null;
        }
        UUID id = restaurant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
