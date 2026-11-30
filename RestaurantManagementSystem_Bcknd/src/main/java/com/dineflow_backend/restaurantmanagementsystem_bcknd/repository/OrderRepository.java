package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Order;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByDiningSession(DiningSession diningSession);
    //To find all the order of the current session.

    //Dashboard required ..........................

    long countByDiningSession_RestaurantTable_Restaurant(Restaurant restaurant);
    // to find total orders.

    long countByDiningSession_RestaurantTable_RestaurantAndStatus(Restaurant restaurant, OrderStatus status);
    //to find the total active orders of the logged in restaurant.

    List<Order> findByDiningSession_RestaurantTable_Restaurant(Restaurant restaurant);
    //service can retrieve all orders belonging to the logged-in restaurant

    List<Order> findByDiningSession_RestaurantTable_RestaurantAndStatus(Restaurant restaurant, OrderStatus status);
    //Filter by the status of the order by the owner.

    List<Order> findByDiningSession_RestaurantTable_RestaurantAndStatusIn(Restaurant restaurant, List<OrderStatus> statuses);
    // Filter by active orders.

    List<Order> findByDiningSession_RestaurantTable_RestaurantAndOrderedAtGreaterThanEqualAndOrderedAtLessThan(
            Restaurant restaurant,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );
}
