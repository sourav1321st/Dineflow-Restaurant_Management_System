package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.CreateOrderRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.OrderItemRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.OrderItemResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order.OrderResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.MenuItem;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Order;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderItem;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.SessionStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.DiningSessionRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.MenuItemRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.OrderItemRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.OrderRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final DiningSessionRepository diningSessionRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;


    // =========================================================
    // CREATE ORDER
    // =========================================================

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {

        // 1. Find dining session
        DiningSession session =
                diningSessionRepository.findById(request.getSessionId())
                        .orElseThrow(() ->
                                new RuntimeException("Dining session not found"));

        // 2. Check session is active
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new RuntimeException(
                    "Cannot place order. Dining session is closed");
        }

        // 3. Create order
        Order order =
                Order.builder()
                        .diningSession(session)
                        .status(OrderStatus.PLACED)
                        .orderedAt(LocalDateTime.now())
                        .build();

        Order savedOrder = orderRepository.save(order);

        // 4. Create order items
        for (OrderItemRequest itemRequest : request.getItems()) {

            // 5. Find menu item
            MenuItem menuItem =
                    menuItemRepository.findById(itemRequest.getMenuItemId())
                            .orElseThrow(() ->
                                    new RuntimeException("Menu item not found"));

            // 6. Check availability
            if (Boolean.FALSE.equals(menuItem.getIsAvailable())) {
                throw new RuntimeException(
                        "Menu item is currently unavailable");
            }

            // 7. Check restaurant
            Long sessionRestaurantId =
                    session.getRestaurantTable()
                            .getRestaurant()
                            .getId();

            Long menuRestaurantId =
                    menuItem.getCategory()
                            .getRestaurant()
                            .getId();

            if (!sessionRestaurantId.equals(menuRestaurantId)) {
                throw new RuntimeException(
                        "Menu item does not belong to this restaurant");
            }

            // 8. Get current price
            BigDecimal unitPrice = menuItem.getPrice();

            // 9. Create order item
            OrderItem orderItem =
                    OrderItem.builder()
                            .order(savedOrder)
                            .menuItem(menuItem)
                            .quantity(itemRequest.getQuantity())
                            .unitPrice(unitPrice)
                            .build();

            orderItemRepository.save(orderItem);
        }

        // 10. Return response
        return mapToResponse(savedOrder);
    }


    // =========================================================
    // GET ORDERS BY SESSION
    // =========================================================

    @Override
    public List<OrderResponse> getOrderBySession(Long sessionId) {

        DiningSession session =
                diningSessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Dining session not found"));

        return orderRepository
                .findByDiningSession(session)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // GET ORDER BY ID
    // =========================================================

    @Override
    public OrderResponse getOrderById(
            Long orderId,
            Long sessionId) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                ));

        if (!order.getDiningSession()
                .getId()
                .equals(sessionId)) {

            throw new RuntimeException(
                    "You are not allowed to view this order"
            );
        }

        return mapToResponse(order);
    }

    // =========================================================
    // GET SINGLE ORDER DETAILS BY ID FOR OWNER SIDE.
    // =========================================================

    @Override
    public OrderResponse getOwnerOrderById(Long orderId) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                ));

        Restaurant currentRestaurant =
                getCurrentRestaurant();

        Restaurant orderRestaurant =
                order.getDiningSession()
                        .getRestaurantTable()
                        .getRestaurant();

        if (!orderRestaurant.getId()
                .equals(currentRestaurant.getId())) {

            throw new AccessDeniedException(
                    "You are not allowed to view this order"
            );
        }

        return mapToResponse(order);
    }


    // =========================================================
    // UPDATE ORDER STATUS
    // =========================================================

    @Override
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus status) {

        // 1. Find order
        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException("Order not found"));

        // 2. Get logged-in restaurant
        Restaurant currentRestaurant = getCurrentRestaurant();

        // 3. Find restaurant that owns the order
        Restaurant orderRestaurant =
                order.getDiningSession()
                        .getRestaurantTable()
                        .getRestaurant();

        // 4. Check ownership
        if (!orderRestaurant.getId().equals(currentRestaurant.getId())) {
            throw new RuntimeException(
                    "You are not allowed to update this order");
        }

        // 5. Validate status transition
        OrderStatus currentStatus = order.getStatus();

        if (!isValidStatusTransition(currentStatus, status)) {
            throw new RuntimeException(
                    "Invalid order status transition: "
                            + currentStatus + " -> " + status);
        }

        // 6. Update status
        order.setStatus(status);

        // 7. Save and return
        Order updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }



    // =========================================================
    // GET ALL THE RECENT ORDERS FOR THE OWNER.
    // =========================================================

    @Override
    public List<OrderResponse> getAllOrdersForOwner() {

        Restaurant currentRestaurant =
                getCurrentRestaurant();

        List<Order> orders =
                orderRepository
                        .findByDiningSession_RestaurantTable_Restaurant(
                                currentRestaurant
                        );

        return orders.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // Filter by order Status by the owner
    // =========================================================

    @Override
    public List<OrderResponse> getOwnerOrdersByStatus(
            OrderStatus status) {

        Restaurant currentRestaurant =
                getCurrentRestaurant();

        List<Order> orders =
                orderRepository
                        .findByDiningSession_RestaurantTable_RestaurantAndStatus(
                                currentRestaurant,
                                status
                        );

        return orders.stream()
                .map(this::mapToResponse)  //converts each Order into the same OrderResponse we've already created.
                .toList();
    }


    // =========================================================
    // FILTER BY ACTIVE ORDER
    // =========================================================


    @Override
    public List<OrderResponse> getActiveOrdersForOwner() {

        Restaurant currentRestaurant =
                getCurrentRestaurant();

        List<OrderStatus> activeStatuses =
                List.of(
                        OrderStatus.PLACED,
                        OrderStatus.CONFIRMED,
                        OrderStatus.PREPARING,
                        OrderStatus.READY
                );

        List<Order> orders =
                orderRepository
                        .findByDiningSession_RestaurantTable_RestaurantAndStatusIn(
                                currentRestaurant,
                                activeStatuses
                        );

        return orders.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // GET ALL ORDERS OF TODAY FOR THE OWNERS.
    // =========================================================

    @Override
    public List<OrderResponse> getTodayOrdersForOwner() {

        Restaurant currentRestaurant =
                getCurrentRestaurant();

        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay =
                today.atStartOfDay();

        LocalDateTime endOfDay =
                today.plusDays(1).atStartOfDay();

        List<Order> orders =
                orderRepository
                        .findByDiningSession_RestaurantTable_RestaurantAndOrderedAtGreaterThanEqualAndOrderedAtLessThan(
                                currentRestaurant,
                                startOfDay,
                                endOfDay
                        );

        return orders.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // RESPONSE MAPPING
    // =========================================================

    private OrderResponse mapToResponse(Order order) {

        List<OrderItem> orderItems =
                orderItemRepository.findByOrder(order);

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderItemResponse> itemResponses =
                orderItems.stream()
                        .map(item -> {

                            BigDecimal totalPrice =
                                    item.getUnitPrice()
                                            .multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity()));

                            return OrderItemResponse.builder()
                                    .orderItemId(item.getId())
                                    .menuItemId(item.getMenuItem().getId())
                                    .menuItemName(item.getMenuItem().getName())
                                    .quantity(item.getQuantity())
                                    .unitPrice(item.getUnitPrice())
                                    .totalPrice(totalPrice)
                                    .build();
                        })
                        .toList();

        for (OrderItem item : orderItems) {

            BigDecimal itemTotal =
                    item.getUnitPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            item.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);
        }

        return OrderResponse.builder()
                .orderId(order.getId())
                .sessionId(order.getDiningSession().getId())
                .orderStatus(order.getStatus())
                .orderAt(order.getOrderedAt())
                .totalAmount(totalAmount)
                .items(itemResponses)
                .build();
    }


    // =========================================================
    // HELPER METHODS
    // =========================================================

    private Restaurant getCurrentRestaurant() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return restaurantRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));
    }


    private boolean isValidStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        if (currentStatus == OrderStatus.PLACED) {
            return newStatus == OrderStatus.CONFIRMED
                    || newStatus == OrderStatus.CANCELLED;
        }

        if (currentStatus == OrderStatus.CONFIRMED) {
            return newStatus == OrderStatus.PREPARING
                    || newStatus == OrderStatus.CANCELLED;
        }

        if (currentStatus == OrderStatus.PREPARING) {
            return newStatus == OrderStatus.READY
                    || newStatus == OrderStatus.CANCELLED;
        }

        if (currentStatus == OrderStatus.READY) {
            return newStatus == OrderStatus.SERVED;
        }

        return false;
    }
}