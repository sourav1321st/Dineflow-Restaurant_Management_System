package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.CreateOrderRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.OrderResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    List<OrderResponse> getOrderBySession(Long sessionId);

    OrderResponse getOrderById(Long orderId, Long sessionId);       //To be modified for secure customer side.

    OrderResponse getOwnerOrderById(Long orderId);      // get Single order details for owner side.

    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);

    List<OrderResponse> getAllOrdersForOwner();

    List<OrderResponse> getOwnerOrdersByStatus(OrderStatus status);

    List<OrderResponse> getActiveOrdersForOwner();

    List<OrderResponse> getTodayOrdersForOwner();

}
