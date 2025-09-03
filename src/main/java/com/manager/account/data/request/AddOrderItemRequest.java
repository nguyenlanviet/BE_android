package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddOrderItemRequest {
    private String foodId;
    private String foodImage;
    private String foodName;
    private String unit;
    private double price;
    private int quantity;
    private String note;
}
