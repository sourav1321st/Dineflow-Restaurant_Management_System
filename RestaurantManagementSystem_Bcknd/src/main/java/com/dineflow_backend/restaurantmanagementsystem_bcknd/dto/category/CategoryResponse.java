package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Builder
public class CategoryResponse {
    private String id;

    private String name;

    private String description;

}
