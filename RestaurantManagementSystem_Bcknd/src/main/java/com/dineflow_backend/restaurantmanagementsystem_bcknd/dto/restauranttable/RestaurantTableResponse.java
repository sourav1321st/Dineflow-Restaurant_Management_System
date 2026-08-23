package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.TableStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Builder
public class RestaurantTableResponse {
    private Long id;

    private Integer tableNumber;

    private Integer capacity;

    private TableStatus status;

    private String qrCode;
}
