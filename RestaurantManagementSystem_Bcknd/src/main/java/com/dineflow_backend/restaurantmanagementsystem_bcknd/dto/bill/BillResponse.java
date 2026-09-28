package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.bill;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class BillResponse {

    private Long sessionId;
    private Long tableId;
    private Integer tableNumber;
    private List<BillItemResponse> items;
    private BigDecimal totalAmount;
}