package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.bill.BillResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<BillResponse> getBillBySession(
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(
                billService.getBillBySession(sessionId)
        );
    }
}