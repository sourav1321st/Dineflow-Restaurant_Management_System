package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.diningsession.DiningSessionResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.DiningSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DiningSessionController {

    private final DiningSessionService diningSessionService;

    @PostMapping("/public/sessions")
    public ResponseEntity<DiningSessionResponse> getOrCreateSession(
            @RequestParam String qrCode) {

        DiningSessionResponse response =
                diningSessionService.getOrCreateSession(qrCode);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/public/sessions/table/{tableId}")
    public ResponseEntity<DiningSessionResponse> getActiveSession(
            @PathVariable Long tableId) {

        DiningSessionResponse response =
                diningSessionService.getActiveSession(tableId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/sessions/{sessionId}/close")
    public ResponseEntity<DiningSessionResponse> closeSessionManually(
            @PathVariable Long sessionId) {

        DiningSessionResponse response =
                diningSessionService.closeSessionManually(sessionId);

        return ResponseEntity.ok(response);
    }
}