package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.RestaurantTable;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    Boolean existsByTableNumberAndRestaurant(Integer TableNumber, Restaurant restaurant);

    List<RestaurantTable> findByRestaurant(Restaurant restaurant);

    Optional<RestaurantTable> findByIdAndRestaurant(Long id, Restaurant restaurant);

    Optional<RestaurantTable> findByQrCode(String qrCode);


    //Dashboard requires methods.........................

    long countByRestaurant(Restaurant restaurant);      // To get restaurant total tables;

    long countByRestaurantAndStatus(Restaurant restaurant, TableStatus status);     //To get the total available table;

}
