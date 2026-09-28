package com.dineflow_backend.restaurantmanagementsystem_bcknd.repository;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Order;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long>{
    List<OrderItem> findByOrder(Order order);

}
