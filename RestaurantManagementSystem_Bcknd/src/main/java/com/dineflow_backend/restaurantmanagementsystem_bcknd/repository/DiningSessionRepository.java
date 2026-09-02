package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.RestaurantTable;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DiningSessionRepository
        extends JpaRepository<DiningSession, Long> {

    Optional<DiningSession> findByRestaurantTableAndStatus(
            RestaurantTable restaurantTable,
            SessionStatus status
    );
}