package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRestaurantProfileRequest {
    private String restaurantName;
    private String ownerName;
    private String phoneNumber;
    private String address;
}
