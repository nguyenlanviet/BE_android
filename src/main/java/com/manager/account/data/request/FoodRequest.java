package com.manager.account.data.request;

import com.manager.account.model.FoodCategory;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDateTime;

@Getter
@Setter
public class FoodRequest {
    @NotBlank(message = "Food name is required")
    private String foodName;

    @Positive(message = "Price must be a positive number")
    private double price;

    @NotBlank(message = "Image is required")
    private String image;

    @NotBlank(message = "Unit is required")
    private String unit;

    @NotNull(message = "Category is required")
    private FoodCategory category;

    private String description;

    private String createdBy;

    private LocalDateTime createdAt;

    private String server;
}
