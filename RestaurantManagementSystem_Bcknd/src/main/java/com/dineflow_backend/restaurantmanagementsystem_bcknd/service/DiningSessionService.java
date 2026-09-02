package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.diningsession.DiningSessionResponse;

public interface DiningSessionService {

    DiningSessionResponse getOrCreateSession(String qrCode);

    DiningSessionResponse getActiveSession(Long tableId);

    DiningSessionResponse closeSessionManually(Long sessionId);

    void closeSessionAfterPayment(Long sessionId);
}