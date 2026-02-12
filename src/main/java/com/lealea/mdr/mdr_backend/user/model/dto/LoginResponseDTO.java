package com.lealea.mdr.mdr_backend.user.model.dto;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.lealea.mdr.mdr_backend.other.model.message.MessageDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Component
@Data
@EqualsAndHashCode(callSuper = false)
public class LoginResponseDTO extends MessageDTO{
    
    private String userId;
    private String userName;
    private String jwt;
    private Boolean requirePwdRefresh;
    private Boolean verifyCode;
    private LocalDate pwdExpiDate;
    private LocalDateTime recentLoginDateTime;
    private Boolean successful;
     
}
