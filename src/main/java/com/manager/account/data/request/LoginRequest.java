package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Server is required")
    private String server;

    public LoginRequest(String employeeId, String password, String server) {
        this.employeeId = employeeId;
        this.password = password;
        this.server = server;
    }
}
