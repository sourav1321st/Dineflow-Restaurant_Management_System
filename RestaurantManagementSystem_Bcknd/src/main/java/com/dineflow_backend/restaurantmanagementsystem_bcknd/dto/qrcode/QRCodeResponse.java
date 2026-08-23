package com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Builder
public class QRCodeResponse {
    private Long tableId;
    private Integer tableNumber;
    private String qrcode;
    private String qrcodeUrl;
}
