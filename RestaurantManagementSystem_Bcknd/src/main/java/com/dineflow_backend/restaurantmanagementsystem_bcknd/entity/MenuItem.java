package com.dineflow_backend.restaurantmanagementsystem_bcknd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(
        name = "menu_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_category_menu_name",
                        columnNames = {"category_id", "name"}
                )
        }
)
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 200)
    private String description;

    private String imageUrl;

    @Column(nullable = false, precision = 10, scale = 2)  //Maximum 10 digits(Precision), Exactly 2 digits after the decimal point(scale)
    private BigDecimal price;

    @Column(nullable = false)
    private Boolean isAvailable = true;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FoodType foodType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
