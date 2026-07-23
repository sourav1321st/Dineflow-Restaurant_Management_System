package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterResponse {
    private Long restaurantId;
    private String restaurantName;
    private String message;
}
