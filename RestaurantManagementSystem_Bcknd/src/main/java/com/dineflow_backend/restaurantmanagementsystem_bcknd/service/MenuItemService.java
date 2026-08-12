package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.CreateMenuItemRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.MenuItemResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.UpdateMenuItemRequest;

import java.util.List;

public interface MenuItemService {

    MenuItemResponse createMenuItem(CreateMenuItemRequest request);

    List<MenuItemResponse> getAllMenuItems();

    List<MenuItemResponse> getMenuItemsByCategory(Long categoryId);

    MenuItemResponse updateMenuItem(Long id,UpdateMenuItemRequest request);

    void deleteMenuItem(Long id);

}
