package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Getter
@Setter
public class TableRequest {

    @NotBlank(message = "Table name is required")
    private String tableName;

    private String createdBy;

    private LocalDateTime createdAt;

    private String server;
}
