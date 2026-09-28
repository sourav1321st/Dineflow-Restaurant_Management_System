package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.dashboard;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class OwnerDashboardResponse {

    private String restaurantName;

    private long totalTables;
    private long availableTables;
    private long occupiedTables;
    private long reservedTables;

    private long totalCategories;
    private long totalMenuItems;

    private long totalOrders;
    private long activeOrders;

    private BigDecimal totalRevenue;

    private BigDecimal todayRevenue;
    private BigDecimal monthlyRevenue;
    private BigDecimal averageDailyRevenue;
}