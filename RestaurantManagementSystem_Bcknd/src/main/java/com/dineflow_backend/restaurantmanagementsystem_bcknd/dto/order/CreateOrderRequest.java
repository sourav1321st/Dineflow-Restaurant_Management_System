package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateOrderRequest {

    @NotNull(message = "Dining session is required.")
    private Long sessionId;

    @NotNull(message = "Order Must Contain at least one item.")
    @Valid          //It tells don't just validate CreateOrderRequest; also validate every OrderItemRequest inside the list.
    private List<OrderItemRequest> items;
}
