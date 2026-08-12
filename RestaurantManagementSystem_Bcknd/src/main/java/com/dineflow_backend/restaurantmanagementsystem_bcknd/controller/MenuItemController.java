package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.CreateMenuItemRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.MenuItemResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.UpdateMenuItemRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menu-items")
public class MenuItemController {
    private final MenuItemService menuItemService;

    @PostMapping
    public ResponseEntity<MenuItemResponse> createMenuItem(
            @Valid @RequestBody CreateMenuItemRequest request) {

        MenuItemResponse response =
                menuItemService.createMenuItem(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<MenuItemResponse>> getAllMenuItems() {

        List<MenuItemResponse> response =
                menuItemService.getAllMenuItems();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<MenuItemResponse>> getMenuItemsByCategory(
            @PathVariable Long categoryId) {

        List<MenuItemResponse> response =
                menuItemService.getMenuItemsByCategory(categoryId);

        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMenuItemRequest request) {

        MenuItemResponse response =
                menuItemService.updateMenuItem(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable Long id) {

        menuItemService.deleteMenuItem(id);

        return ResponseEntity.noContent().build();
    }
}
