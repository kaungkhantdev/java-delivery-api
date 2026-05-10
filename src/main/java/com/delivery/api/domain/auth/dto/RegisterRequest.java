package com.delivery.api.domain.auth.dto;

import com.delivery.api.domain.user.entity.Role;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @Email @NotBlank
    private String email;

    @NotBlank @Size(min = 8)
    private String password;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    private String phone;

    // CUSTOMER by default, can register as RESTAURANT_OWNER or DRIVER
    private Role role = Role.CUSTOMER;
}
