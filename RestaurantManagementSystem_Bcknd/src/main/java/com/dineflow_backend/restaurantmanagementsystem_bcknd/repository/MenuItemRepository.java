package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Category;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.MenuItem;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface MenuItemRepository extends JpaRepository<MenuItem, Long>{
    boolean existsByNameIgnoreCaseAndCategory(String name, Category category);
    List<MenuItem> findByCategory(Category category);
    Optional<MenuItem> findByIdAndCategory(Long id, Category category);
    List<MenuItem> findByCategory_Restaurant(Restaurant restaurant);
    List<MenuItem> findByCategoryAndIsAvailableTrue(Category category);


    //Dashboard required .........
    long countByCategory_Restaurant(Restaurant restaurant);
    //Total menu items belong to the restaurant and MenuItem --> Category --> Restaurant
}
