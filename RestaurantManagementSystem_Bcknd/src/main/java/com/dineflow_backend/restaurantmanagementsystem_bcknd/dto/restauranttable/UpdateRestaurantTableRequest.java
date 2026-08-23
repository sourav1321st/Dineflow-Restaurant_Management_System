package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.TableStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRestaurantTableRequest {
    @NotNull(message = "Table number is required")
    @Min(value = 1, message = "Table number must be greater than 0")
    private Integer tableNumber;

    @NotNull(message = "Table capacity is required")
    @Min(value = 1, message = "Table capacity must be at least 1")
    private Integer capacity;

}
