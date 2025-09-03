package com.manager.account.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Setter
@Getter
@Document(collection = "users")
public class User {

    @Id
    private String id;

    private String employeeId;

    private String displayName;

    private String role;

    private LocalDateTime createdAt;

    private String createdBy;

    private String password;

    private String server;

    // Constructors
    public User(
            String employeeId,
            String displayName,
            String role,
            LocalDateTime createdAt,
            String createdBy,
            String password,
            String server
    ) {
        this.employeeId = employeeId;
        this.displayName = displayName;
        this.role = role;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.password = password;
        this.server = server;
    }
}
