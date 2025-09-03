package com.manager.account.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@SuppressWarnings("MethodDoesntCallSuperMethod")
public class OrderItem {
    private String foodId;
    private String foodImage;
    private String foodName;
    private String unit;
    private double price;
    private int quantity;
    private String note;

    public OrderItem(String foodId, String foodImage, String foodName, String unit, double price, int quantity, String note) {
        this.foodId = foodId;
        this.foodImage = foodImage;
        this.foodName = foodName;
        this.unit = unit;
        this.price = price;
        this.quantity = quantity;
        this.note = note;
    }

    public OrderItem clone() {
        return new OrderItem(
                this.foodId,
                this.foodImage,
                this.foodName,
                this.unit,
                this.price,
                this.quantity,
                this.note
        );
    }
}
