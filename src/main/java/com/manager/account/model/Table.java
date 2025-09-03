package com.manager.account.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Setter
@Getter
@Document(collection = "tables")
public class Table {

    @Id
    private String id;

    private String tableName;

    private String createdBy;

    private LocalDateTime createdAt;

    private String server;

    private String currentOrderId; // nếu có thì là bàn đang được order

    public Table(String tableName, String createdBy, LocalDateTime createdAt, String server, String currentOrderId) {
        this.tableName = tableName;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.server = server;
        this.currentOrderId = currentOrderId;
    }
}
