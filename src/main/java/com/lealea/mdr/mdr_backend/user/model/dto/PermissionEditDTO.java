package com.lealea.mdr.mdr_backend.user.model.dto;
import java.util.List;

import com.lealea.mdr.mdr_backend.other.model.message.MessageDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class PermissionEditDTO extends MessageDTO{
    
    // SCA
    private String roId;
    private List<String> functionIdList;
}
