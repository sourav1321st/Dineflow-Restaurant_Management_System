package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.CreateRestaurantTableRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.RestaurantTableResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.UpdateRestaurantTableRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.restauranttable.UpdateTableStatusRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.RestaurantTable;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.TableStatus;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantTableRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.RestaurantTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestaurantTableServiceImpl implements RestaurantTableService{


    // Helper method just to prevent the code block repetition in the actual methods.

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

    private RestaurantTableResponse mapToResponse(
            RestaurantTable table) {

        return RestaurantTableResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .capacity(table.getCapacity())
                .status(table.getStatus())
                .qrCode(table.getQrCode())
                .build();
    }

    private String generateQrCode() {       //qr code generation method

        return UUID.randomUUID().toString();
    }

    //--------------------------------------------------------------------

    private final RestaurantTableRepository restaurantTableRepository;
    private final RestaurantRepository restaurantRepository;

    @Override
    public RestaurantTableResponse createTable(
            CreateRestaurantTableRequest request) {
        Restaurant restaurant = getCurrentRestaurant();

        if (restaurantTableRepository
                .existsByTableNumberAndRestaurant(
                        request.getTableNumber(),
                        restaurant)) {

            throw new RuntimeException(
                    "Table number already exists in this restaurant");
        }
        RestaurantTable table = new RestaurantTable();

        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setStatus(TableStatus.AVAILABLE);
        table.setRestaurant(restaurant);
        table.setQrCode(generateQrCode());

        RestaurantTable savedTable = restaurantTableRepository.save(table);


        return mapToResponse(savedTable);
    }

    @Override
    public List<RestaurantTableResponse> getAllTables() {
        Restaurant restaurant = getCurrentRestaurant();

        List<RestaurantTable> tables = restaurantTableRepository.findByRestaurant(restaurant);

        return tables.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public RestaurantTableResponse getTableById(Long id) {

        Restaurant restaurant = getCurrentRestaurant();

        RestaurantTable table =
                restaurantTableRepository
                        .findByIdAndRestaurant(id, restaurant)
                        .orElseThrow(() ->
                                new RuntimeException("Table not found"));

        return mapToResponse(table);
    }

    @Override
    public RestaurantTableResponse updateTable(
            Long id,
            UpdateRestaurantTableRequest request) {

        Restaurant restaurant = getCurrentRestaurant();

        RestaurantTable table =
                restaurantTableRepository
                        .findByIdAndRestaurant(id, restaurant)
                        .orElseThrow(() ->
                                new RuntimeException("Table not found"));

        if (!table.getTableNumber().equals(request.getTableNumber())
                && restaurantTableRepository
                .existsByTableNumberAndRestaurant(
                        request.getTableNumber(),
                        restaurant)) {

            throw new RuntimeException(
                    "Table number already exists in this restaurant.");
        }

        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());

        RestaurantTable updatedTable =
                restaurantTableRepository.save(table);

        return mapToResponse(updatedTable);
    }

    @Override
    public void updateTableStatus(
            Long id,
            UpdateTableStatusRequest request) {

        Restaurant restaurant = getCurrentRestaurant();

        RestaurantTable table =
                restaurantTableRepository
                        .findByIdAndRestaurant(id, restaurant)
                        .orElseThrow(() ->
                                new RuntimeException("Table not found"));

        table.setStatus(request.getStatus());

        restaurantTableRepository.save(table);
    }
    @Override
    public void deleteTable(Long id) {

        Restaurant restaurant = getCurrentRestaurant();

        RestaurantTable table =
                restaurantTableRepository
                        .findByIdAndRestaurant(id, restaurant)
                        .orElseThrow(() ->
                                new RuntimeException("Table not found"));

        restaurantTableRepository.delete(table);
    }
}
