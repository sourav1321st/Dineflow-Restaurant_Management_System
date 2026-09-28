package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.dashboard.OwnerDashboardResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.PaymentStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.TableStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.CategoryRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.MenuItemRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.OrderRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.PaymentRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantTableRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.OwnerDashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OwnerDashboardServiceImpl implements OwnerDashboardService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository restaurantTableRepository;
    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;


    @Override
    public OwnerDashboardResponse getDashboard() {

        // Get the currently logged-in restaurant
        Restaurant restaurant = getCurrentRestaurant();


        // ---------------------------------------
        // TABLE INFORMATION
        // ---------------------------------------

        long totalTables =
                restaurantTableRepository
                        .countByRestaurant(restaurant);

        long availableTables =
                restaurantTableRepository
                        .countByRestaurantAndStatus(
                                restaurant,
                                TableStatus.AVAILABLE
                        );

        long occupiedTables =
                restaurantTableRepository
                        .countByRestaurantAndStatus(
                                restaurant,
                                TableStatus.OCCUPIED
                        );

        long reservedTables =
                restaurantTableRepository
                        .countByRestaurantAndStatus(
                                restaurant,
                                TableStatus.RESERVED
                        );


        // ---------------------------------------
        // MENU INFORMATION
        // ---------------------------------------

        long totalCategories =
                categoryRepository
                        .countByRestaurant(restaurant);

        long totalMenuItems =
                menuItemRepository
                        .countByCategory_Restaurant(restaurant);


        // ---------------------------------------
        // ORDER INFORMATION
        // ---------------------------------------

        long totalOrders =
                orderRepository
                        .countByDiningSession_RestaurantTable_Restaurant(
                                restaurant
                        );

        long activeOrders =
                orderRepository
                        .findByDiningSession_RestaurantTable_Restaurant(
                                restaurant
                        )
                        .stream()
                        .filter(order ->
                                order.getStatus() == OrderStatus.PLACED
                                        || order.getStatus() == OrderStatus.CONFIRMED
                                        || order.getStatus() == OrderStatus.PREPARING
                                        || order.getStatus() == OrderStatus.READY
                        )
                        .count();


        // ---------------------------------------
        // TOTAL REVENUE
        // ---------------------------------------

        BigDecimal totalRevenue =
                paymentRepository
                        .sumAmountByRestaurantAndStatus(
                                restaurant,
                                PaymentStatus.SUCCESS
                        );


        // ---------------------------------------
        // TODAY'S REVENUE
        // ---------------------------------------

        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay =
                today.atStartOfDay();

        LocalDateTime endOfDay =
                today.atTime(23, 59, 59);

        BigDecimal todayRevenue =
                paymentRepository
                        .sumAmountByRestaurantAndStatusAndDateRange(
                                restaurant,
                                PaymentStatus.SUCCESS,
                                startOfDay,
                                endOfDay
                        );


        // ---------------------------------------
        // MONTHLY REVENUE
        // ---------------------------------------

        LocalDateTime startOfMonth =
                today
                        .withDayOfMonth(1)
                        .atStartOfDay();

        LocalDateTime now =
                LocalDateTime.now();

        BigDecimal monthlyRevenue =
                paymentRepository
                        .sumAmountByRestaurantAndStatusAndMonth(
                                restaurant,
                                PaymentStatus.SUCCESS,
                                startOfMonth,
                                now
                        );


        // ---------------------------------------
        // AVERAGE DAILY REVENUE
        // ---------------------------------------

        int daysPassed =
                today.getDayOfMonth();

        BigDecimal averageDailyRevenue =
                monthlyRevenue.divide(
                        BigDecimal.valueOf(daysPassed),
                        2,
                        RoundingMode.HALF_UP
                );


        // ---------------------------------------
        // BUILD DASHBOARD RESPONSE
        // ---------------------------------------

        return OwnerDashboardResponse
                .builder()
                .restaurantName(
                        restaurant.getRestaurantName()
                )

                .totalTables(totalTables)

                .availableTables(availableTables)

                .occupiedTables(occupiedTables)

                .reservedTables(reservedTables)

                .totalCategories(totalCategories)

                .totalMenuItems(totalMenuItems)

                .totalOrders(totalOrders)

                .activeOrders(activeOrders)

                .totalRevenue(totalRevenue)

                .todayRevenue(todayRevenue)

                .monthlyRevenue(monthlyRevenue)

                .averageDailyRevenue(
                        averageDailyRevenue
                )

                .build();
    }


    // ---------------------------------------
    // GET CURRENT LOGGED-IN RESTAURANT
    // ---------------------------------------

    private Restaurant getCurrentRestaurant() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email =
                authentication.getName();

        return restaurantRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Restaurant not found"
                        )
                );
    }
}