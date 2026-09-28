package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Category;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {

    //SELECT * FROM categories WHERE restaurant_id = ?;
    List<Category> findByRestaurant(Restaurant restaurant);

    //SELECT * FROM categories WHERE id = ? AND restaurant_id = ?;
    Optional<Category> findByIdAndRestaurant(Long id, Restaurant restaurant);

    Boolean existsByNameAndRestaurant(String name, Restaurant restaurant);

    // Dashboard requires method...............
    long countByRestaurant(Restaurant restaurant);  // Total categories of the logged-in restaurant.

}
