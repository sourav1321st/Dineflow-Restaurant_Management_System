package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.FoodType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateMenuItemRequest {

    @NotBlank(message = "Menu item name cannot be empty.")
    @Size(max = 50, message = "Cannot exceed more than 50 characters.")
    private String name;

    @NotNull(message = "Description is required.")
    @Size(max = 150, message = "cannot exceed more than 150 characters.")
    private String description;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero.")
    private BigDecimal price;

    private String imageUrl;

    @NotNull(message = "Food type is required.")
    private FoodType foodType;

    @NotNull(message = "category is required.")
    private Long categoryId;

    @NotNull(message = "Availability status is required.")
    private Boolean isAvailable;

}
