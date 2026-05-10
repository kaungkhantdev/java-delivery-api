package com.delivery.api.domain.driver.mapper;

import com.delivery.api.domain.driver.dto.response.DriverResponse;
import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.user.entity.User;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-10T08:21:45+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class DriverMapperImpl implements DriverMapper {

    @Override
    public DriverResponse toResponse(Driver driver) {
        if ( driver == null ) {
            return null;
        }

        DriverResponse.DriverResponseBuilder driverResponse = DriverResponse.builder();

        driverResponse.userId( driverUserId( driver ) );
        driverResponse.phone( driverUserPhone( driver ) );
        driverResponse.id( driver.getId() );
        driverResponse.vehicleType( driver.getVehicleType() );
        driverResponse.vehiclePlate( driver.getVehiclePlate() );
        driverResponse.vehicleColor( driver.getVehicleColor() );
        driverResponse.status( driver.getStatus() );
        driverResponse.currentLatitude( driver.getCurrentLatitude() );
        driverResponse.currentLongitude( driver.getCurrentLongitude() );
        driverResponse.rating( driver.getRating() );
        driverResponse.totalDeliveries( driver.getTotalDeliveries() );
        driverResponse.verified( driver.isVerified() );

        driverResponse.fullName( driver.getUser().getFullName() );

        return driverResponse.build();
    }

    private UUID driverUserId(Driver driver) {
        if ( driver == null ) {
            return null;
        }
        User user = driver.getUser();
        if ( user == null ) {
            return null;
        }
        UUID id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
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
}
