package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long orderId;
    private Long sessionId;
    private OrderStatus orderStatus;
    private LocalDateTime orderAt;
    private BigDecimal totalAmount;
    private List<OrderItemResponse> items;
}
