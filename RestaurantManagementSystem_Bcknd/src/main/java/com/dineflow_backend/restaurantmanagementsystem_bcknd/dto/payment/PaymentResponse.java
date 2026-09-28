package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class PaymentResponse {

    private Long paymentId;
    private Long sessionId;
    private BigDecimal amount;
    private PaymentStatus status;
    private LocalDateTime paidAt;
}