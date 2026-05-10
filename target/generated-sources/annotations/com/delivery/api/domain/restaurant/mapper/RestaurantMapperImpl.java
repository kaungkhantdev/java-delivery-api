package com.delivery.api.domain.restaurant.mapper;

import com.delivery.api.domain.restaurant.dto.response.RestaurantResponse;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-10T08:21:45+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class RestaurantMapperImpl implements RestaurantMapper {

    @Override
    public RestaurantResponse toResponse(Restaurant restaurant) {
        if ( restaurant == null ) {
            return null;
        }

        RestaurantResponse.RestaurantResponseBuilder restaurantResponse = RestaurantResponse.builder();

        restaurantResponse.id( restaurant.getId() );
        restaurantResponse.name( restaurant.getName() );
        restaurantResponse.description( restaurant.getDescription() );
        restaurantResponse.address( restaurant.getAddress() );
        restaurantResponse.latitude( restaurant.getLatitude() );
        restaurantResponse.longitude( restaurant.getLongitude() );
        restaurantResponse.phone( restaurant.getPhone() );
        restaurantResponse.imageUrl( restaurant.getImageUrl() );
        restaurantResponse.cuisineType( restaurant.getCuisineType() );
        restaurantResponse.minimumOrderAmount( restaurant.getMinimumOrderAmount() );
        restaurantResponse.openTime( restaurant.getOpenTime() );
        restaurantResponse.closeTime( restaurant.getCloseTime() );
        restaurantResponse.status( restaurant.getStatus() );
        restaurantResponse.rating( restaurant.getRating() );
        restaurantResponse.totalRatings( restaurant.getTotalRatings() );

        restaurantResponse.open( restaurant.isOpen() );

        return restaurantResponse.build();
    }
}
