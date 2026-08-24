package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.FoodType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PublicMenuItemResponse {
    private Long menuItemId;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private FoodType foodType;

}
