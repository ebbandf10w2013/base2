package com.lealea.mdr.mdr_backend.other.model.dto;
import com.lealea.mdr.mdr_backend.other.model.message.MessageDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class NormalResponseDTO extends MessageDTO{
    
    private Object data;            // 資料
}
