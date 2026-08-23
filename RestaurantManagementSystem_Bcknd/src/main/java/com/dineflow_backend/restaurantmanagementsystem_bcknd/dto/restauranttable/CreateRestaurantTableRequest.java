package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRestaurantTableRequest {

    @NotNull(message = "Table Number cannot be empty.")
    @Min(value = 1, message = "Table number must be at leat 1.")
    private Integer tableNumber;

    @NotNull(message = "Enter the capacity of the table.")
    @Min(value = 1, message = "Table capacity must be at least 1.")
    private Integer capacity;
}
