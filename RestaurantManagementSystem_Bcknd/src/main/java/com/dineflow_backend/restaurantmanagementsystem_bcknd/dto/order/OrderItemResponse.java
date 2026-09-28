package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {

    private Long orderItemId;

    private Long menuItemId;

    private String menuItemName;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalPrice;
}