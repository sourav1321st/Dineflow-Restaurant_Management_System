package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "Enter your email address")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Enter your password")
    private String password;
}
