package com.lealea.mdr.mdr_backend.user.model.dto;
import com.lealea.mdr.mdr_backend.annotation.NormalPKAllowChar;
import com.lealea.mdr.mdr_backend.other.model.message.MessageDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AssociationEditDTO extends MessageDTO{

    // 必填欄位
    @NotBlank(message = "不得為空")
    @Size(max = 20, message = "長度不得超過20個字")
    @NormalPKAllowChar(maxLength = 20)
    private String associationId;

    @NotBlank(message = "不得為空")
    @Size(max = 50, message = "長度不得超過50個字")
    private String associationName;
    

    // 一般欄位
    @Size(min = 8, max = 8, message = "格式需為8個數字")
    private String businessId;

    @Size(max = 50, message = "長度不得超過50個字")
    private String tel;

    @Size(max = 10, message = "長度不得超過10個字")
    private String city;

    @Size(max = 10, message = "長度不得超過10個字")
    private String district;

    @Size(max = 10, message = "長度不得超過10個字")
    private String zipCode;

    @Size(max = 100, message = "長度不得超過100個字")
    private String address;

    @Size(max = 10, message = "長度不得超過10個字")
    private String committeeChairName;

    @Size(max = 9, message = "長度不得超過9個字")
    private String taxNum;

    @Size(max = 1, message = "長度不得超過1個字")
    private String associationPrefix;

    private final String enable = "Y";
}
