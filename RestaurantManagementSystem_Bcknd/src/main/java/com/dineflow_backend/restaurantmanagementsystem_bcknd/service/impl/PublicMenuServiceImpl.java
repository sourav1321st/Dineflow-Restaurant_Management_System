package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu.PublicCategoryResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu.PublicMenuItemResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.publicmenu.PublicMenuResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Category;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.MenuItem;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.RestaurantTable;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.CategoryRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.MenuItemRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantTableRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.PublicMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PublicMenuServiceImpl implements PublicMenuService {

    public final RestaurantTableRepository restaurantTableRepository;
    public final CategoryRepository categoryRepository;
    public final MenuItemRepository menuItemRepository;

    @Override
    public PublicMenuResponse getPublicMenu(String qrCode) {
        RestaurantTable table = restaurantTableRepository
                .findByQrCode(qrCode)
                .orElseThrow(()-> new RuntimeException("Invalid QR code."));

        Restaurant restaurant = table.getRestaurant();

        List<Category> categories = categoryRepository.findByRestaurant(restaurant);

        List<PublicCategoryResponse> categoryResponses =
                categories.stream()
                        .map(this::mapToPublicCategoryResponse)  //means: Take every Category and pass it to mapToPublicCategoryResponse()
                        .toList();

        return PublicMenuResponse.builder()
                .restaurantId(restaurant.getId())
                .restaurantName(restaurant.getRestaurantName())
                .tableId(table.getId())
                .tableNumber(table.getTableNumber())
                .categories(categoryResponses)
                .build();
    }

    //
    private PublicCategoryResponse mapToPublicCategoryResponse(
            Category category) {

        List<MenuItem> menuItems =
                menuItemRepository.findByCategoryAndIsAvailableTrue(
                        category
                );

        List<PublicMenuItemResponse> itemResponses =
                menuItems.stream()
                        .map(this::mapToPublicMenuItemResponse)
                        .toList();

        return PublicCategoryResponse.builder()
                .categoryId(category.getId())
                .categoryName(category.getName())
                .items(itemResponses)
                .build();
    }

    private PublicMenuItemResponse mapToPublicMenuItemResponse(
            MenuItem menuItem) {

        return PublicMenuItemResponse.builder()
                .menuItemId(menuItem.getId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(menuItem.getPrice())
                .imageUrl(menuItem.getImageUrl())
                .foodType(menuItem.getFoodType())
                .build();
    }
}
