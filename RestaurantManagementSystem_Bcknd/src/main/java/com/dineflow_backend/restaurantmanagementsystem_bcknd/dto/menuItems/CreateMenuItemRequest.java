package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.FoodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateMenuItemRequest {

    @NotBlank(message = "Enter Name of the Item.")
    @Size(max = 100,message = "Cannot exceed more than 100 Characters")
    private String name;

    @Size(max = 200,message = "Cannot exceed more than 200 characters")
    private String description;

    @NotNull(message = "Enter the price of the item.")
    private BigDecimal price;

    private String imageUrl;

    @NotNull(message = "food type is required.")
    private FoodType foodType;

    @NotNull(message = "Category is required")
    private Long categoryId;

}
