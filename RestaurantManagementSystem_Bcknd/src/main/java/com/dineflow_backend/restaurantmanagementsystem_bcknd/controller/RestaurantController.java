package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.LoginRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.LoginResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.RegisterRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.RegisterResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile.RestaurantProfileResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile.UpdateRestaurantProfileRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;

    @PostMapping("/register")
    public RegisterResponse registerRestaurant(@Valid @RequestBody RegisterRequest request){   //(Here RegisterRequest came from dto)
         return restaurantService.registerRestaurant(request); //here registerRestaurant came from "RestaurantService" file.
                                                        //also here the data is transfer to the service files.
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginRestaurant(
            @Valid @RequestBody LoginRequest request) {
        System.out.println("Login Controller Called");

        LoginResponse response = restaurantService.loginRestaurant(request);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public ResponseEntity<RestaurantProfileResponse> getRestaurantProfile() {

        RestaurantProfileResponse response =
                restaurantService.getRestaurantProfile();

        return ResponseEntity.ok(response);
    }
    @PutMapping("/me")
    public ResponseEntity<RestaurantProfileResponse> updateRestaurantProfile(
            @RequestBody UpdateRestaurantProfileRequest request) {

        return ResponseEntity.ok(
                restaurantService.updateRestaurantProfile(request)
        );
    }
}

