package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {

    private String displayName;
    private String password;
    private String role;

    public UserUpdateRequest(String displayName, String password, String role) {
        this.displayName = displayName;
        this.password = password;
        this.role = role;
    }
}
