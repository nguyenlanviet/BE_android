package com.manager.account.data.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class CopyItemsRequest {
    @NotBlank(message = "Source table is not blank")
    String sourceTableId;

    @NotBlank(message = "Target table is not blank")
    String targetTableId;
}
