package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class RestaurantProfileResponse {
    private Long id;
    private String restaurantName;
    private String ownerName;
    private String email;
    private String phoneNumber;
    private String address;
}
