package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode.QRCodeResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.qrcode.QRCodeScanResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.RestaurantTable;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantTableRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.QrCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QrCodeServiceImpl implements QrCodeService {
    private final RestaurantTableRepository restaurantTableRepository;
    private final RestaurantRepository restaurantRepository;
    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public QRCodeResponse getQRCode(Long tableId){
        Restaurant restaurant = getCurrentRestaurant();

        RestaurantTable table = restaurantTableRepository
                .findByIdAndRestaurant(tableId, restaurant)
                .orElseThrow(()->new RuntimeException("Table not found."));

        String qrCodeUrl =
                frontendUrl + "/menu/qr/" + table.getQrCode();

        return QRCodeResponse.builder()
                .tableId(table.getId())
                .tableNumber(table.getTableNumber())
                .qrcode(table.getQrCode())
                .qrcodeUrl(qrCodeUrl)
                .build();
    }

    @Override
    public byte[] generateQRCodeImage(Long tableId) {

        Restaurant restaurant = getCurrentRestaurant();

        RestaurantTable table =
                restaurantTableRepository
                        .findByIdAndRestaurant(tableId, restaurant)
                        .orElseThrow(() ->
                                new RuntimeException("Table not found"));

        String qrCodeUrl =
                frontendUrl + "/menu/qr/" + table.getQrCode();

        try {

            Map<EncodeHintType, Object> hints = new HashMap<>();  //Just an optional setting to generate QR code like giving it a margin with value.
            hints.put(EncodeHintType.MARGIN, 1);


            // Here it tells Take qrCodeUrl, make it a QR_CODE, with width 300 and height 300.
            BitMatrix bitMatrix =
                    new MultiFormatWriter().encode(
                            qrCodeUrl,
                            BarcodeFormat.QR_CODE,
                            300,
                            300,
                            hints
                    );

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(      // To generate the PNG Image.
                    bitMatrix,
                    "PNG",
                    outputStream
            );

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to generate QR code",
                    e
            );
        }
    }

    @Override
    public QRCodeScanResponse resolveQRCode(String qrCode) {        //Customer side Interaction by using QRCode.

        RestaurantTable table =
                restaurantTableRepository
                        .findByQrCode(qrCode)
                        .orElseThrow(() ->
                                new RuntimeException("Invalid QR code"));

        Restaurant restaurant = table.getRestaurant();

        return QRCodeScanResponse.builder()
                .restaurantId(restaurant.getId())
                .restaurantName(restaurant.getRestaurantName())
                .tableId(table.getId())
                .tableNumber(table.getTableNumber())
                .build();
    }


    //------------------Helper method----------------------------------
    private Restaurant getCurrentRestaurant() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        return restaurantRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));
    }

//-----------------------------------------------------------------------
}
