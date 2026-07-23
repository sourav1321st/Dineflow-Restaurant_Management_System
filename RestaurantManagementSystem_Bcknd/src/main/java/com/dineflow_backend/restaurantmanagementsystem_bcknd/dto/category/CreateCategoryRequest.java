package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCategoryRequest {

    @NotBlank(message = "Fill the name")
    @Size(max = 50, message = "Cannot exceed 50 characters")
    private String name;

    @Size(max = 100,message = "Cannot exceed more than 100 characters")
    private String description;
}
