package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.LoginRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.LoginResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.RegisterRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.auth.RegisterResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile.RestaurantProfileResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restaurantprofile.UpdateRestaurantProfileRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.security.JwtService;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;



import java.util.Optional;


@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;



    @Override
    public RegisterResponse registerRestaurant(RegisterRequest request) {
        Optional<Restaurant> existingRestaurant = restaurantRepository.findByEmail(request.getEmail());

        if (existingRestaurant.isPresent()){
            throw new RuntimeException("Email already registered");
        }
        Restaurant restaurant = new Restaurant();

        restaurant.setRestaurantName(request.getRestaurantName());
        restaurant.setOwnerName(request.getOwnerName());
        restaurant.setEmail(request.getEmail());
        restaurant.setPassword(passwordEncoder.encode(request.getPassword()));
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setAddress(request.getAddress());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        return RegisterResponse.builder()
                .restaurantId(savedRestaurant.getId())
                .restaurantName(savedRestaurant.getRestaurantName())
                .message("Restaurant registered successfully.")
                .build();

    }
    @Override
    public LoginResponse loginRestaurant(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        Restaurant restaurant = restaurantRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid Email or Password"));

        String token = jwtService.generateToken(restaurant);

        return LoginResponse.builder()
                .restaurantId(restaurant.getId())
                .restaurantName(restaurant.getRestaurantName())
                .token(token)
                .build();
    }

    @Override
    public RestaurantProfileResponse getRestaurantProfile() {

        //Here we are extracting the authentication object from the SecurityContextHolder.
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        /*Since our CustomUserDetailsService uses the restaurant's email as the username,
         getName() returns that email here.*/

        String email = authentication.getName();

        /*Here we are using the email to fetch the corresponding Restaurant entity.
        If the restaurant don't exist in the database, we throw an exception instead of returning null.*/
        Restaurant restaurant = restaurantRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        /* Check the "mapToRestaurantProfileResponse" method which is just below.
          This removes duplicate code and is a good habit to develop. */
        return mapToRestaurantProfileResponse(restaurant);
    }

    @Override
    public RestaurantProfileResponse updateRestaurantProfile(
            UpdateRestaurantProfileRequest request) {

        // here we first identify who is logged in. and get it from SecurityContextHolder.
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        //we extract the username and email is the username in our project.
        String email = authentication.getName();

        //we fetch the existing one from the database by its email, If it doesn't exist throw an exception.
        Restaurant restaurant = restaurantRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // we are updating the required information.
        restaurant.setRestaurantName(request.getRestaurantName());
        restaurant.setOwnerName(request.getOwnerName());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setAddress(request.getAddress());

        //Now we are storing or updating the modified information.
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);

        /* Check the "mapToRestaurantProfileResponse" method which is just below.
           This removes duplicate code and is a good habit to develop.*/
        return mapToRestaurantProfileResponse(updatedRestaurant);
    }

    /*This method is removing duplicate code and is a good habit to develop. */
    private RestaurantProfileResponse mapToRestaurantProfileResponse(Restaurant restaurant) {

        /*We're creating a new DTO using Lombok's Builder pattern.
        Each setter maps a field from the entity to the response:*/
        return RestaurantProfileResponse.builder()
                .id(restaurant.getId())
                .restaurantName(restaurant.getRestaurantName())
                .ownerName(restaurant.getOwnerName())
                .email(restaurant.getEmail())
                .phoneNumber(restaurant.getPhoneNumber())
                .address(restaurant.getAddress())
                .build();     //It creates the immutable RestaurantProfileResponse object and returns it.
    }
}
