package com.seerworks.ai.rag.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AccountDto extends BaseDto {
    private String userName;
    private String password;
    private String firstName;
    private String lastName;
}
