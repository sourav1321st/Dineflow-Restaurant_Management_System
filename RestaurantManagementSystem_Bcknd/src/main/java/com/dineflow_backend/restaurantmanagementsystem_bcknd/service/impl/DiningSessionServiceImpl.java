package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.diningsession.DiningSessionResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.DiningSession;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.RestaurantTable;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.SessionStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.DiningSessionRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantTableRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.DiningSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DiningSessionServiceImpl
        implements DiningSessionService {

    private final DiningSessionRepository diningSessionRepository;

    private final RestaurantTableRepository restaurantTableRepository;

    private final RestaurantRepository restaurantRepository;


    // ==================================================
    // GET OR CREATE SESSION
    // ==================================================

    @Override
    public DiningSessionResponse getOrCreateSession(String qrCode) {

        RestaurantTable table =
                restaurantTableRepository.findByQrCode(qrCode)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid QR code"
                                ));

        return diningSessionRepository
                .findByRestaurantTableAndStatus(
                        table,
                        SessionStatus.ACTIVE
                )
                .map(this::mapToResponse)
                .orElseGet(() ->
                        createNewSession(table)
                );
    }


    // ==================================================
    // CREATE NEW SESSION
    // ==================================================

    private DiningSessionResponse createNewSession(
            RestaurantTable table) {

        DiningSession session =
                DiningSession.builder()
                        .restaurantTable(table)
                        .status(SessionStatus.ACTIVE)
                        .startedAt(LocalDateTime.now())
                        .build();

        DiningSession savedSession =
                diningSessionRepository.save(session);

        return mapToResponse(savedSession);
    }


    // ==================================================
    // GET ACTIVE SESSION
    // ==================================================

    @Override
    public DiningSessionResponse getActiveSession(
            Long tableId) {

        RestaurantTable table =
                restaurantTableRepository.findById(tableId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Table not found"
                                ));

        DiningSession session =
                diningSessionRepository
                        .findByRestaurantTableAndStatus(
                                table,
                                SessionStatus.ACTIVE
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No active session found"
                                ));

        return mapToResponse(session);
    }


    // ==================================================
    // MANUAL CLOSE - RESTAURANT OWNER
    // ==================================================

    @Override
    public DiningSessionResponse closeSessionManually(
            Long sessionId) {

        // 1. Find the session

        DiningSession session =
                diningSessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Dining session not found"
                                ));


        // 2. Check if already closed

        if (session.getStatus() == SessionStatus.CLOSED) {

            throw new RuntimeException(
                    "Dining session is already closed"
            );
        }


        // 3. Get currently authenticated restaurant

        Restaurant currentRestaurant =
                getCurrentRestaurant();


        // 4. Get restaurant which owns this session

        Restaurant sessionRestaurant =
                session.getRestaurantTable()
                        .getRestaurant();


        // 5. Check ownership

        if (!sessionRestaurant.getId()
                .equals(currentRestaurant.getId())) {

            throw new RuntimeException(
                    "You are not allowed to close this session"
            );
        }


        // 6. Close the session

        DiningSession closedSession =
                closeSessionInternal(session);


        // 7. Return response

        return mapToResponse(closedSession);
    }


    // ==================================================
    // AUTOMATIC CLOSE AFTER PAYMENT
    // ==================================================

    @Override
    public void closeSessionAfterPayment(
            Long sessionId) {

        DiningSession session =
                diningSessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Dining session not found"
                                ));


        closeSessionInternal(session);
    }


    // ==================================================
    // COMMON CLOSE LOGIC
    // ==================================================

    private DiningSession closeSessionInternal(
            DiningSession session) {

        if (session.getStatus() == SessionStatus.CLOSED) {
            return session;
        }

        session.setStatus(SessionStatus.CLOSED);

        session.setClosedAt(
                LocalDateTime.now()
        );

        return diningSessionRepository.save(session);
    }


    // ==================================================
    // GET CURRENT RESTAURANT
    // ==================================================

    private Restaurant getCurrentRestaurant() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email =
                authentication.getName();

        return restaurantRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Restaurant not found"
                        ));
    }


    // ==================================================
    // ENTITY → DTO
    // ==================================================

    private DiningSessionResponse mapToResponse(
            DiningSession session) {

        RestaurantTable table =
                session.getRestaurantTable();

        Restaurant restaurant =
                table.getRestaurant();

        return DiningSessionResponse.builder()
                .sessionId(session.getId())
                .restaurantId(restaurant.getId())
                .restaurantName(
                        restaurant.getRestaurantName()
                )
                .tableId(table.getId())
                .tableNumber(table.getTableNumber())
                .status(session.getStatus())
                .startedAt(session.getStartedAt())
                .closedAt(session.getClosedAt())
                .build();
    }
}