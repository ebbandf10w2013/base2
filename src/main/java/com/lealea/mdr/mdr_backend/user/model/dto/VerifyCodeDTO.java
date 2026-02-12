package com.lealea.mdr.mdr_backend.user.model.dto;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class VerifyCodeDTO {
    
    private String verifyCode;
    private LocalDateTime generateTime;


}
