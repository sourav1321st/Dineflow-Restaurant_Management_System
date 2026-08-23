package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.CreateRestaurantTableRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.RestaurantTableResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.UpdateRestaurantTableRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.UpdateTableStatusRequest;

import java.util.List;

public interface RestaurantTableService {

    RestaurantTableResponse createTable(
            CreateRestaurantTableRequest request
    );

    List<RestaurantTableResponse> getAllTables();

    RestaurantTableResponse getTableById(Long id);

    RestaurantTableResponse updateTable(
            Long id,
            UpdateRestaurantTableRequest request
    );
    void updateTableStatus(
            Long id,
            UpdateTableStatusRequest request
    );

    void deleteTable(Long id);
}