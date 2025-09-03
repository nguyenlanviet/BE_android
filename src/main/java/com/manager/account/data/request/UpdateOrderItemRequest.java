package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderItemRequest {
    private String foodId;
    private int quantity;
    private String note;
}
