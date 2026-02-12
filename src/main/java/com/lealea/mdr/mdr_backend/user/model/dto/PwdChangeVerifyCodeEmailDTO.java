package com.lealea.mdr.mdr_backend.user.model.dto;
import lombok.Data;

@Data
public class PwdChangeVerifyCodeEmailDTO {

    private String userId;
    private String verifyCode;
    private String newPassword;
}
