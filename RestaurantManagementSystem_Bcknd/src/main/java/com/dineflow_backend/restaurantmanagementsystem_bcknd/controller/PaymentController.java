package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment.CreatePaymentRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment.PaymentResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request) {

        return ResponseEntity.ok(
                paymentService.createPayment(request)
        );
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<PaymentResponse> getPaymentBySession(
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(
                paymentService.getPaymentBySession(sessionId)
        );
    }
}