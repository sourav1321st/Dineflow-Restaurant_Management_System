package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.bill.BillResponse;

public interface BillService {

    BillResponse getBillBySession(Long sessionId);
}