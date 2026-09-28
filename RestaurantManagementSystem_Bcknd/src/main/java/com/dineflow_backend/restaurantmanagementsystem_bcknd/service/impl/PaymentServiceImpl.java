package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment.CreatePaymentRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.payment.PaymentResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Payment;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.PaymentStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.SessionStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.DiningSessionRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.PaymentRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.BillService;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.DiningSessionService;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    // Used to save/find payment records in the database
    private final PaymentRepository paymentRepository;

    // Used to find the dining session for which payment is being made
    private final DiningSessionRepository diningSessionRepository;

    // Used to get the final bill amount
    // BillService is responsible for calculating the bill
    private final BillService billService;

    // Used to close the dining session after successful payment
    private final DiningSessionService diningSessionService;


    @Override
    public PaymentResponse createPayment(CreatePaymentRequest request) {

        // Get the sessionId sent by the customer
        // Example: sessionId = 50
        DiningSession session = diningSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("Session not found"));


        // Payment is allowed only for an ACTIVE dining session
        // If session is already CLOSED, customer cannot pay again
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new RuntimeException("Session is already closed");
        }


        // Check whether payment has already been created for this session
        // This prevents creating multiple payments for the same session
        Payment existingPayment = paymentRepository.findByDiningSession(session)
                .orElse(null);


        // If payment already exists, return that payment
        // instead of creating another one
        if (existingPayment != null) {
            return mapToResponse(existingPayment);
        }


        // Ask BillService to calculate the bill for this session
        // BillService finds all orders/items and calculates the total
        BigDecimal totalAmount = billService
                .getBillBySession(session.getId())
                .getTotalAmount();


        // Make sure there is actually something to pay
        // compareTo() returns:
        // 0  -> equal
        // -1 -> smaller
        // 1  -> greater
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("No payable amount found");
        }


        // Create a Payment object in Java memory
        // At this point it has not yet been saved to the database
        Payment payment = Payment.builder()
                .diningSession(session)              // Payment belongs to this session
                .amount(totalAmount)                  // Store the calculated bill amount
                .status(PaymentStatus.SUCCESS)       // Currently simulating successful payment
                .paidAt(LocalDateTime.now())         // Store payment time
                .build();


        // Save the payment object into the payments table
        Payment savedPayment = paymentRepository.save(payment);


        // Payment was successful, so automatically close the dining session
        // Customer does not manually close the session
        diningSessionService.closeSessionAfterPayment(session.getId());


        // Convert Payment entity into PaymentResponse
        // and send the result back to the controller
        return mapToResponse(savedPayment);
    }


    @Override
    public PaymentResponse getPaymentBySession(Long sessionId) {

        // Find the dining session using the sessionId
        DiningSession session = diningSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));


        // Find the payment associated with this dining session
        Payment payment = paymentRepository.findByDiningSession(session)
                .orElseThrow(() -> new RuntimeException("Payment not found"));


        // Convert Payment entity into PaymentResponse
        return mapToResponse(payment);
    }


    // Helper method:
    // Converts Payment entity into PaymentResponse DTO
    private PaymentResponse mapToResponse(Payment payment) {

        return PaymentResponse.builder()
                .paymentId(payment.getId())                    // Payment ID
                .sessionId(payment.getDiningSession().getId()) // Session ID
                .amount(payment.getAmount())                  // Paid amount
                .status(payment.getStatus())                  // Payment status
                .paidAt(payment.getPaidAt())                  // Payment time
                .build();
    }
}