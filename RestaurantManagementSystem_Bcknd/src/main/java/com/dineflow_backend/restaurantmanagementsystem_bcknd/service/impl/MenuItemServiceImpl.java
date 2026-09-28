package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.CreateMenuItemRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.MenuItemResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.menuItems.UpdateMenuItemRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Category;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.MenuItem;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.CategoryRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.MenuItemRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl implements MenuItemService {
    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;


/*These are just the helper methods which we will use in the actual method here
* it helps us in avoiding the code repetition.*/
    private Restaurant getCurrentRestaurant() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return restaurantRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));
    }

    private MenuItemResponse mapToMenuItemResponse(MenuItem menuItem) {

        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(menuItem.getPrice())
                .imageUrl(menuItem.getImageUrl())
                .isAvailable(menuItem.getIsAvailable())
                .foodType(menuItem.getFoodType())
                .categoryId(menuItem.getCategory().getId())
                .categoryName(menuItem.getCategory().getName())
                .build();
    }



    //-------Actual Methods----------

    @Override
    public MenuItemResponse createMenuItem(CreateMenuItemRequest request) {
        Restaurant restaurant = getCurrentRestaurant();  //Check if the authorization is valid or not.


        Category category = categoryRepository
                .findByIdAndRestaurant(                     //This is a custom repository method we created earlier.
                        request.getCategoryId(),
                        restaurant
                )
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        if (menuItemRepository.existsByNameIgnoreCaseAndCategory(           //Duplicate checking for the category.
                request.getName(),
                category)) {

            throw new RuntimeException(
                    "Menu item with this name already exists in this category.");
        }

        MenuItem menuItem = new MenuItem();

        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setImageUrl(request.getImageUrl());
        menuItem.setFoodType(request.getFoodType());
        menuItem.setCategory(category);

        MenuItem savedMenuItem =
                menuItemRepository.save(menuItem);

        return mapToMenuItemResponse(savedMenuItem);
    }

    @Override
    public List<MenuItemResponse> getAllMenuItems(){
        Restaurant restaurant = getCurrentRestaurant();

        List<MenuItem> menuItems =
                menuItemRepository.findByCategory_Restaurant(restaurant);

        return menuItems.stream()       // A Stream is basically a way to process the objects one by one. (ex: MenuItem → MenuItem → MenuItem)
                .map(this::mapToMenuItemResponse)       //map() means:Take each object and convert it into something else.
                                                        //"this::mapToMenuItemResponse" means: For every menuItem, call mapToMenuItemResponse(menuItem) we can also write .map(menuItem -> mapToMenuItemResponse(menuItem))
                .toList();          //Collect all these processed objects into a List.
    }

    @Override
    public List<MenuItemResponse> getMenuItemsByCategory(Long categoryId) {

        Restaurant restaurant = getCurrentRestaurant();

        Category category = categoryRepository
                .findByIdAndRestaurant(categoryId, restaurant)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        List<MenuItem> menuItems =
                menuItemRepository.findByCategory(category);

        return menuItems.stream()
                .map(this::mapToMenuItemResponse)
                .toList();
    }

    @Override
    public MenuItemResponse updateMenuItem(
            Long id,
            UpdateMenuItemRequest request) {

        Restaurant restaurant = getCurrentRestaurant();

        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Menu item not found"));

        Category currentCategory = menuItem.getCategory();

        if (!currentCategory.getRestaurant().getId()
                .equals(restaurant.getId())) {

            throw new RuntimeException("Menu item not found");
        }

        Category category = categoryRepository
                .findByIdAndRestaurant(
                        request.getCategoryId(),
                        restaurant
                )
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        if (!menuItem.getName().equalsIgnoreCase(request.getName())
                || !currentCategory.getId().equals(category.getId())) {

            if (menuItemRepository.existsByNameIgnoreCaseAndCategory(
                    request.getName(),
                    category)) {

                throw new RuntimeException(
                        "Menu item with this name already exists in this category.");
            }
        }

        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setImageUrl(request.getImageUrl());
        menuItem.setFoodType(request.getFoodType());
        menuItem.setIsAvailable(request.getIsAvailable());
        menuItem.setCategory(category);

        MenuItem updatedMenuItem =
                menuItemRepository.save(menuItem);

        return mapToMenuItemResponse(updatedMenuItem);
    }

    @Override
    public void deleteMenuItem(Long id){

        Restaurant restaurant = getCurrentRestaurant();

        MenuItem menuItem = menuItemRepository
                .findById(id)
                .orElseThrow(()-> new RuntimeException("Menu Item not found."));

        Category category = menuItem.getCategory();

        if(!category.getRestaurant()
                .getId().equals(restaurant.getId())){
            throw new RuntimeException("Menu item not found.");
        }

        menuItemRepository.delete(menuItem);

    }
}
