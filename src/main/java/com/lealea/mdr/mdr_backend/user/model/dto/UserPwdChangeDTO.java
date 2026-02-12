package com.lealea.mdr.mdr_backend.user.model.dto;
import lombok.Data;

@Data
public class UserPwdChangeDTO {
    
    private String userId;
    private String oldPassword;
    private String newPassword;
}
