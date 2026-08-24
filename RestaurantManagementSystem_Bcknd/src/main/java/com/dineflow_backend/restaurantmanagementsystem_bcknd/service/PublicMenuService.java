package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu.PublicMenuResponse;

public interface PublicMenuService {
    PublicMenuResponse getPublicMenu(String qrCode);
}
