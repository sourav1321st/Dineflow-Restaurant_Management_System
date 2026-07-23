package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginResponse {

    private String restaurantName;

    private Long restaurantId;

    private String token;
}
