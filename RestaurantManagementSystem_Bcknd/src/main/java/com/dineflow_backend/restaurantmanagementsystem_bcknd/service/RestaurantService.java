package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.LoginRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.LoginResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.RegisterRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.RegisterResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile.RestaurantProfileResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile.UpdateRestaurantProfileRequest;


public interface RestaurantService {
    RegisterResponse registerRestaurant(RegisterRequest request);

    LoginResponse loginRestaurant(LoginRequest request);

    RestaurantProfileResponse getRestaurantProfile();

    RestaurantProfileResponse updateRestaurantProfile(UpdateRestaurantProfileRequest request);

}
