package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.CategoryRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;



}
