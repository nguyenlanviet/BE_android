package com.manager.account.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.time.LocalDateTime;

@Setter
@Getter
@Document(collection = "foods")
public class Food {
    @Id
    private String id;

    private String foodName;

    private String image;

    private double price;

    private String unit;

    @Enumerated(EnumType.STRING)
    private FoodCategory category;

    private String createdBy;

    private LocalDateTime createdAt;

    private String server;

    private String description;

    public Food(
            String foodName,
            String image,
            double price,
            String unit,
            FoodCategory category,
            String description,
            String createdBy,
            LocalDateTime createdAt,
            String server
    ) {
        this.foodName = foodName;
        this.image = image;
        this.price = price;
        this.unit = unit;
        this.category = category;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.server = server;
        this.description = description;
    }
}
