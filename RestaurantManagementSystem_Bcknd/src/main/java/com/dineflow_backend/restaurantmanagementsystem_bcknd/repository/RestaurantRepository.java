package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    Optional<Restaurant> findByEmail(String email);

}
