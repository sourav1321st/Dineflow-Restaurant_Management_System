package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.CreateRestaurantTableRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.RestaurantTableResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.UpdateRestaurantTableRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.UpdateTableStatusRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.RestaurantTableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class RestaurantTableController {

    private final RestaurantTableService restaurantTableService;

    @PostMapping
    public ResponseEntity<RestaurantTableResponse> createTable(
            @Valid @RequestBody CreateRestaurantTableRequest request) {

        RestaurantTableResponse response =
                restaurantTableService.createTable(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantTableResponse>> getAllTables() {

        List<RestaurantTableResponse> response =
                restaurantTableService.getAllTables();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantTableResponse> getTableById(
            @PathVariable Long id) {

        RestaurantTableResponse response =
                restaurantTableService.getTableById(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantTableResponse> updateTable(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRestaurantTableRequest request) {

        RestaurantTableResponse response =
                restaurantTableService.updateTable(id, request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateTableStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTableStatusRequest request) {

        restaurantTableService.updateTableStatus(id, request);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(
            @PathVariable Long id) {

        restaurantTableService.deleteTable(id);

        return ResponseEntity.noContent().build();
    }
}