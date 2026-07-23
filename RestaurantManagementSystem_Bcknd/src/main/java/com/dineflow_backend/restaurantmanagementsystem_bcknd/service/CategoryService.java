package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category.CategoryResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category.CreateCategoryRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category.UpdateCategoryRequest;

import java.util.List;

public interface CategoryService {          //here the interface for performing the CRUD operation for category feature.

    //It's the method for creating a category
    CategoryResponse createCategory(CreateCategoryRequest request);

    //This method is for Reviewing all the categories of the restaurant.
    List<CategoryResponse> getAllCategories();

    //This method update the category if we want to edit it.
    CategoryResponse updateCategory(Long id, UpdateCategoryRequest request);

    //here the method will delete the category.
    void deleteCategory(Long id);
}
