package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.FoodType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder

public class MenuItemResponse {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String imageUrl;

    private Boolean isAvailable;

    private FoodType foodType;

    private Long categoryId;

    private String categoryName;
}
