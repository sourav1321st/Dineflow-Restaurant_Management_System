package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.diningsession;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.SessionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DiningSessionResponse {

    private Long sessionId;

    private Long restaurantId;

    private String restaurantName;

    private Long tableId;

    private Integer tableNumber;

    private SessionStatus status;

    private LocalDateTime startedAt;

    private LocalDateTime closedAt;
}