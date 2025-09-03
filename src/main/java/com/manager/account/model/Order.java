package com.manager.account.model;

import com.manager.account.entity.OrderWithCreatorDTO;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.persistence.Id;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "orders")
@Getter
@Setter
public class Order {

    @Id
    private String id;

    private String tableId;
    private String server;

    private LocalDateTime createdAt;

    private String createdBy;

    private OrderStatus status;

    private List<OrderItem> items = new ArrayList<>();

    private double totalAmount;

    public OrderWithCreatorDTO convert() {
        OrderWithCreatorDTO dto = new OrderWithCreatorDTO();
        dto.setId(id);
        dto.setTableId(tableId);
        dto.setServer(server);
        dto.setCreatedAt(createdAt);
        dto.setCreatedBy(createdBy);
        dto.setStatus(status);
        dto.setItems(items);
        dto.setTotalAmount(totalAmount);

        return dto;
    }
}
