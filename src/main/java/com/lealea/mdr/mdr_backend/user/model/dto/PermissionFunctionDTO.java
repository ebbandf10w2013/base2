package com.lealea.mdr.mdr_backend.user.model.dto;
import java.util.List;

import com.lealea.mdr.mdr_backend.user.model.FunctionGroupModel;
import com.lealea.mdr.mdr_backend.user.model.FunctionModel;

import lombok.Data;

@Data
public class PermissionFunctionDTO {
    
    private FunctionGroupModel functionGroupModel;
    private List<FunctionModel> functionModelList;

}
