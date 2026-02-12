package com.lealea.mdr.mdr_backend.user.model.dto;
import com.lealea.mdr.mdr_backend.annotation.NormalPKAllowChar;
import com.lealea.mdr.mdr_backend.other.model.message.MessageDTO;
import com.lealea.mdr.mdr_backend.user.model.systemParaEnum.UserStateEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AccountAddDTO extends MessageDTO{
    
    // 必填欄位
    @NotBlank(message = "不得為空")
    @Size(max = 50, message = "長度不得超過50個字")
    @NormalPKAllowChar(maxLength = 50)
    private String userId;

    @NotBlank(message = "不得為空")
    private String password;

    // SCA
    @NotBlank(message = "不得為空")
    @Size(max = 20, message = "長度不得超過20個字")
    private String roId;

    @NotBlank(message = "不得為空")
    @Size(max = 20, message = "長度不得超過20個字")
    private String associationId;
    

    // 一般欄位
    @Size(max = 20, message = "長度不得超過20個字")
    private String userName;
    
    @Size(max = 200, message = "長度不得超過200個字")
    @Email(message = "電子郵件位址格式錯誤")
    private String email;

    private final Integer loginFailTimes = 0;
    private final Boolean requirePwdRefresh = true;
    private final String userState = UserStateEnum.ENABLE;

}
