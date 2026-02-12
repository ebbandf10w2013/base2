package com.lealea.mdr.mdr_backend.user.model.dto;
import lombok.Data;

@Data
public class UserLoginDTO {
    
    private String randomUUID;
    private String verifyCode;
    private String userId;
    private String password;
}
