package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class QRCodeScanResponse {

    private Long restaurantId;

    private String restaurantName;

    private Long tableId;

    private Integer tableNumber;
}