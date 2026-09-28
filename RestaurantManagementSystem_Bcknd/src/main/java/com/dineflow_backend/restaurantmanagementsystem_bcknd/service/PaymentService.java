package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment.CreatePaymentRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment.PaymentResponse;


public interface PaymentService{

    PaymentResponse createPayment(CreatePaymentRequest request);
    PaymentResponse getPaymentBySession(Long sessionId);

}
