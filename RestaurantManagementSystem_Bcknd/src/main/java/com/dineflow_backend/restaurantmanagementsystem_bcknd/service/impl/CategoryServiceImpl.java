package com.dineflow_backend.restaurantmanagementsystem_bcknd.service.impl;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category.CategoryResponse;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category.CreateCategoryRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.dto.category.UpdateCategoryRequest;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Category;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.CategoryRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;

    //This method reduce the repeating of same code block while returning in methods.
    private CategoryResponse mapToCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
    @Override
    public CategoryResponse createCategory(CreateCategoryRequest request){


        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Restaurant restaurant = restaurantRepository
                .findByEmail(email)
                .orElseThrow(()->
                        new RuntimeException("Restaurant not found"));

        if (categoryRepository.existsByNameAndRestaurant(
                request.getName(),
                restaurant)){
            throw new RuntimeException("Category already exists");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setRestaurant(restaurant);

        Category savedCategory = categoryRepository.save(category);

        return mapToCategoryResponse(savedCategory);
    }

    @Override
    public List<CategoryResponse> getAllCategories(){

    //Here this portion can be turned into a helper method to avoid repeating the same code in every service method.
        //------------------------------------------------------------------------------------
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();
        Restaurant restaurant = restaurantRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Restaurant not found"));
        //-------------------------------------------------------------------------------------

        List<Category> categories = categoryRepository.findByRestaurant(restaurant);
        return categories.stream()
                .map(this::mapToCategoryResponse)
                .toList();
    }

    @Override
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();
        Restaurant restaurant = restaurantRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Restaurant not found"));

        Category category = categoryRepository.findByIdAndRestaurant(id, restaurant)
                .orElseThrow(()-> new RuntimeException("Category not found"));

        if(!category.getName().equalsIgnoreCase(request.getName())
            && categoryRepository.existsByNameAndRestaurant(request.getName(), restaurant)){
            throw new RuntimeException("Category Already exists");
        }
        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updateCategory = categoryRepository.save(category);

        return mapToCategoryResponse(updateCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        Restaurant restaurant = restaurantRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Restaurant not found"));

        Category category = categoryRepository.findByIdAndRestaurant(id, restaurant)
                .orElseThrow(()->new RuntimeException("Category not found"));

        categoryRepository.delete(category);
    }
}
