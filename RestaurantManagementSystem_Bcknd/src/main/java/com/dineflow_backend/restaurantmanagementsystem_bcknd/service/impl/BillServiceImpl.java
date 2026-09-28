package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.bill.BillItemResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.bill.BillResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Order;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderItem;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.DiningSessionRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.OrderItemRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.OrderRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BillServiceImpl implements BillService {

    private final DiningSessionRepository diningSessionRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    public BillResponse getBillBySession(Long sessionId) {

        DiningSession session = diningSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<Order> orders = orderRepository.findByDiningSession(session);

        List<BillItemResponse> billItems = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Order order : orders) {

            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }

            List<OrderItem> orderItems = orderItemRepository.findByOrder(order);

            for (OrderItem item : orderItems) {

                BigDecimal totalPrice = item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                BillItemResponse billItem = BillItemResponse.builder()
                        .orderId(order.getId())
                        .menuItemId(item.getMenuItem().getId())
                        .menuItemName(item.getMenuItem().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(totalPrice)
                        .build();

                billItems.add(billItem);

                totalAmount = totalAmount.add(totalPrice);
            }
        }

        return BillResponse.builder()
                .sessionId(session.getId())
                .tableId(session.getRestaurantTable().getId())
                .tableNumber(session.getRestaurantTable().getTableNumber())
                .items(billItems)
                .totalAmount(totalAmount)
                .build();
    }
}