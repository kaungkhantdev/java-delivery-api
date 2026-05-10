package com.delivery.api.domain.driver.mapper;

import com.delivery.api.domain.driver.dto.response.DriverResponse;
import com.delivery.api.domain.driver.entity.Driver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DriverMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "fullName", expression = "java(driver.getUser().getFullName())")
    @Mapping(target = "phone", source = "user.phone")
    DriverResponse toResponse(Driver driver);
}
