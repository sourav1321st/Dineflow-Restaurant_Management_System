package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu;


import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PublicMenuResponse {
    private Long restaurantId;

    private String restaurantName;

    private Long tableId;

    private Integer tableNumber;

    private List<PublicCategoryResponse> categories;
}
