package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.CreateOrderRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.OrderResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/public/orders")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping("/public/orders/session/{sessionId}")
    public ResponseEntity<List<OrderResponse>> getOrdersBySession(
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(orderService.getOrderBySession(sessionId));
    }

    @GetMapping("/public/orders/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long orderId,
            @RequestParam Long sessionId) {

        return ResponseEntity.ok(
                orderService.getOrderById(
                        orderId,
                        sessionId
                )
        );
    }

    @GetMapping("/owner/orders/{orderId}")
    public ResponseEntity<OrderResponse> getOwnerOrderById(
            @PathVariable Long orderId) {

        OrderResponse response =
                orderService.getOwnerOrderById(orderId);

        return ResponseEntity.ok(response);
    }



    @PatchMapping("/orders/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, status)
        );
    }
    @GetMapping("/owner/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrdersForOwner() {

        List<OrderResponse> orders =
                orderService.getAllOrdersForOwner();

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/owner/orders/filter")
    public ResponseEntity<List<OrderResponse>> getOwnerOrdersByStatus(
            @RequestParam OrderStatus status) {

        List<OrderResponse> orders =
                orderService.getOwnerOrdersByStatus(status);

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/owner/orders/active")
    public ResponseEntity<List<OrderResponse>> getActiveOrdersForOwner() {

        List<OrderResponse> orders =
                orderService.getActiveOrdersForOwner();

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/owner/orders/today")
    public ResponseEntity<List<OrderResponse>> getTodayOrdersForOwner() {

        List<OrderResponse> orders =
                orderService.getTodayOrdersForOwner();

        return ResponseEntity.ok(orders);
    }
}