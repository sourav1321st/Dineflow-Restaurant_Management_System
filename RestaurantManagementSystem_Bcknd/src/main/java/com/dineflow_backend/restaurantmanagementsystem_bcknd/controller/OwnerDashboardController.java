package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.dashboard.OwnerDashboardResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.OwnerDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class OwnerDashboardController {

    private final OwnerDashboardService ownerDashboardService;

    @GetMapping
    public ResponseEntity<OwnerDashboardResponse> getDashboard() {

        OwnerDashboardResponse response =
                ownerDashboardService.getDashboard();

        return ResponseEntity.ok(response);
    }
}