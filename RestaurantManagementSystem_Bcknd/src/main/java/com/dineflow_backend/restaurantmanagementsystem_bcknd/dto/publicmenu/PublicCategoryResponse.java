package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PublicCategoryResponse {
    private long categoryId;
    private String categoryName;
    private List<PublicMenuItemResponse> items;
}
