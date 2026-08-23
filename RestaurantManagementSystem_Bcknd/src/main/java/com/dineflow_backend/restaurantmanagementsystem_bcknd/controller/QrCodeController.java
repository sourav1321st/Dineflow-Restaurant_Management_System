package com.dineflow_backend.restaurantmanagementsystem_bcknd.controller;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode.QRCodeResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode.QRCodeScanResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.QrCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr-codes")
@RequiredArgsConstructor
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @GetMapping("/table/{tableId}")
    public ResponseEntity<QRCodeResponse> getQRCode(
            @PathVariable Long tableId) {

        QRCodeResponse response =
                qrCodeService.getQRCode(tableId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/table/{tableId}/image")
    public ResponseEntity<byte[]> getQRCodeImage(
            @PathVariable Long tableId) {

        byte[] qrCodeImage =
                qrCodeService.generateQRCodeImage(tableId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=table-" + tableId + "-qr.png"
                )
                .contentType(MediaType.IMAGE_PNG)
                .body(qrCodeImage);
    }

    @GetMapping("/resolve/{qrCode}")
    public ResponseEntity<QRCodeScanResponse> resolveQRCode(
            @PathVariable String qrCode) {

        QRCodeScanResponse response =
                qrCodeService.resolveQRCode(qrCode);

        return ResponseEntity.ok(response);
    }
}