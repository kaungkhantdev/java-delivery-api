package com.delivery.api.domain.order.mapper;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.menu.entity.MenuItem;
import com.delivery.api.domain.order.dto.response.OrderResponse;
import com.delivery.api.domain.order.entity.Order;
import com.delivery.api.domain.order.entity.OrderItem;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.user.entity.User;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-10T08:21:45+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderResponse.OrderResponseBuilder orderResponse = OrderResponse.builder();

        orderResponse.restaurant( toRestaurantSummary( order.getRestaurant() ) );
        orderResponse.driver( toDriverSummary( order.getDriver() ) );
        orderResponse.items( orderItemListToOrderItemResponseList( order.getItems() ) );
        orderResponse.id( order.getId() );
        orderResponse.status( order.getStatus() );
        orderResponse.subtotal( order.getSubtotal() );
        orderResponse.deliveryFee( order.getDeliveryFee() );
        orderResponse.totalAmount( order.getTotalAmount() );
        orderResponse.deliveryAddress( order.getDeliveryAddress() );
        orderResponse.deliveryLat( order.getDeliveryLat() );
        orderResponse.deliveryLng( order.getDeliveryLng() );
        orderResponse.customerNote( order.getCustomerNote() );
        orderResponse.createdAt( order.getCreatedAt() );
        orderResponse.updatedAt( order.getUpdatedAt() );

        return orderResponse.build();
    }

    @Override
    public OrderResponse.RestaurantSummary toRestaurantSummary(Restaurant restaurant) {
        if ( restaurant == null ) {
            return null;
        }

        OrderResponse.RestaurantSummary.RestaurantSummaryBuilder restaurantSummary = OrderResponse.RestaurantSummary.builder();

        restaurantSummary.id( restaurant.getId() );
        restaurantSummary.name( restaurant.getName() );
        restaurantSummary.address( restaurant.getAddress() );
        restaurantSummary.phone( restaurant.getPhone() );

        return restaurantSummary.build();
    }

    @Override
    public OrderResponse.DriverSummary toDriverSummary(Driver driver) {
        if ( driver == null ) {
            return null;
        }

        OrderResponse.DriverSummary.DriverSummaryBuilder driverSummary = OrderResponse.DriverSummary.builder();

        driverSummary.id( driver.getId() );
        driverSummary.phone( driverUserPhone( driver ) );
        driverSummary.currentLat( driver.getCurrentLatitude() );
        driverSummary.currentLng( driver.getCurrentLongitude() );
        driverSummary.vehicleType( driver.getVehicleType() );
        driverSummary.vehiclePlate( driver.getVehiclePlate() );

        driverSummary.fullName( driver.getUser().getFullName() );

        return driverSummary.build();
    }

    @Override
    public OrderResponse.OrderItemResponse toItemResponse(OrderItem item) {
        if ( item == null ) {
            return null;
        }

        OrderResponse.OrderItemResponse.OrderItemResponseBuilder orderItemResponse = OrderResponse.OrderItemResponse.builder();

        orderItemResponse.menuItemId( itemMenuItemId( item ) );
        orderItemResponse.menuItemName( itemMenuItemName( item ) );
        orderItemResponse.id( item.getId() );
        orderItemResponse.quantity( item.getQuantity() );
        orderItemResponse.unitPrice( item.getUnitPrice() );
        orderItemResponse.specialInstructions( item.getSpecialInstructions() );

        orderItemResponse.subtotal( item.getSubtotal() );

        return orderItemResponse.build();
    }

    protected List<OrderResponse.OrderItemResponse> orderItemListToOrderItemResponseList(List<OrderItem> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderResponse.OrderItemResponse> list1 = new ArrayList<OrderResponse.OrderItemResponse>( list.size() );
        for ( OrderItem orderItem : list ) {
            list1.add( toItemResponse( orderItem ) );
        }

        return list1;
    }

    private String driverUserPhone(Driver driver) {
        if ( driver == null ) {
            return null;
        }
        User user = driver.getUser();
        if ( user == null ) {
            return null;
        }
        String phone = user.getPhone();
        if ( phone == null ) {
            return null;
        }
        return phone;
    }

    private UUID itemMenuItemId(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }
        MenuItem menuItem = orderItem.getMenuItem();
        if ( menuItem == null ) {
            return null;
        }
        UUID id = menuItem.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String itemMenuItemName(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }
        MenuItem menuItem = orderItem.getMenuItem();
        if ( menuItem == null ) {
            return null;
        }
        String name = menuItem.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
