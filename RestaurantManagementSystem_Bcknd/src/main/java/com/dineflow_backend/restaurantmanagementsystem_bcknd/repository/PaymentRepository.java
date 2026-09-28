package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Payment;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.PaymentStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long>{

    Optional<Payment> findByDiningSession(DiningSession diningSession);


    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.diningSession.restaurantTable.restaurant = :restaurant
        AND p.status = :status
        """)
    BigDecimal sumAmountByRestaurantAndStatus(
            @Param("restaurant") Restaurant restaurant,
            @Param("status") PaymentStatus status
    );

    // JPQL Query:
// JPQL works with our Java Entity classes and their relationships,
// instead of directly working with database tables and columns.
//
// We need to calculate the total revenue of a restaurant.
// Only payments with the given status (normally SUCCESS) are included.
//
// Relationship path:
// Payment
//   ↓
// DiningSession
//   ↓
// RestaurantTable
//   ↓
// Restaurant
//
// p.diningSession.restaurantTable.restaurant
// means:
// "Go from Payment → DiningSession → RestaurantTable → Restaurant"
//
// SUM(p.amount) calculates the total payment amount.
//
// COALESCE(..., 0) ensures that if there are no matching payments
// and SUM returns NULL, we get 0 instead.
//
// Hibernate/JPA converts this JPQL into actual SQL
// and sends that SQL to the MySQL database.
//
// We use @Query here because this query needs SUM() and
// filtering through multiple entity relationships.
// A simple JpaRepository derived method is not suitable/readable for this case.


    //Today's revenue-----------
    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.diningSession.restaurantTable.restaurant = :restaurant
        AND p.status = :status
        AND p.paidAt >= :startOfDay
        AND p.paidAt <= :endOfDay
        """)
    BigDecimal sumAmountByRestaurantAndStatusAndDateRange(
            @Param("restaurant") Restaurant restaurant,
            @Param("status") PaymentStatus status,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );



    //Monthly revenue----------------
    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.diningSession.restaurantTable.restaurant = :restaurant
        AND p.status = :status
        AND p.paidAt >= :startOfMonth
        AND p.paidAt <= :now
        """)
    BigDecimal sumAmountByRestaurantAndStatusAndMonth(
            @Param("restaurant") Restaurant restaurant,
            @Param("status") PaymentStatus status,
            @Param("startOfMonth") LocalDateTime startOfMonth,
            @Param("now") LocalDateTime now
    );
}
