package com.dineflow_backend.restaurantmanagementsystem_bcknd.service;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode.QRCodeResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode.QRCodeScanResponse;

public interface QrCodeService {
    QRCodeResponse getQRCode(Long tableId);

    byte[] generateQRCodeImage(Long tableId);

    QRCodeScanResponse resolveQRCode(String qrCode);

}
