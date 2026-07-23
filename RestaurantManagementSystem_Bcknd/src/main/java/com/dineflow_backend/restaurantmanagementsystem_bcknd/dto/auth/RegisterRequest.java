package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class RegisterRequest {

    @NotBlank(message = "Cannot be empty")
    private String restaurantName;

    @NotBlank(message = "Cannot be empty")
    private String ownerName;

    @NotBlank(message = "Email Required *" )
    @Email(message = "Invalid Format")
    private String email;

    @NotBlank(message = "Fill Password *")
    @Size(min = 8, max = 15, message = "Password must be 8-15 characters long")
    private String password;

    @NotBlank(message = "Phone Number Required*")
    @Pattern(regexp = "^[0-9]{10}$", message = "Invalid*")
    private String phoneNumber;

    @NotBlank(message = "Address Required*")
    private String address;

}
