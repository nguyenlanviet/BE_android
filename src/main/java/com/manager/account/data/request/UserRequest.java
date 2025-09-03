package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Getter
@Setter
public class UserRequest {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "Display name is required")
    private String displayName;

    @Pattern(regexp = "WAITER|ADMIN", message = "Role must be either 'WAITER' or 'ADMIN'")
    private String role = "WAITER";

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Server is required")
    private String server;

    private String createdBy;

    public UserRequest(String employeeId, String displayName, String role, String password, String createdBy, String server) {
        this.employeeId = employeeId;
        this.displayName = displayName;
        this.role = role;
        this.password = password;
        this.createdBy = createdBy;
        this.server = server;
    }
}
