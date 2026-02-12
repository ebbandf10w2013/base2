package com.lealea.mdr.mdr_backend.user.model.dto;
import com.lealea.mdr.mdr_backend.annotation.NormalPKAllowChar;
import com.lealea.mdr.mdr_backend.other.model.message.MessageDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class RoleEditDTO extends MessageDTO {

    // 必填欄位
    // SCA
    @NotBlank(message = "不得為空")
    @Size(max = 20, message = "長度不得超過20個字")
    @NormalPKAllowChar(maxLength = 20)
    private String roId;
    
    // SCA
    @NotBlank(message = "不得為空")
    @Size(max = 20, message = "長度不得超過20個字")
    private String roName;

}
