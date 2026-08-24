package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu.PublicMenuResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.PublicMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/menu")
@RequiredArgsConstructor
public class PublicMenuController {

    private final PublicMenuService publicMenuService;

    @GetMapping("/{qrCode}")
    public ResponseEntity<PublicMenuResponse> getPublicMenu(
            @PathVariable String qrCode) {

        PublicMenuResponse response =
                publicMenuService.getPublicMenu(qrCode);

        return ResponseEntity.ok(response);
    }
}