package com.lealea.mdr.mdr_backend.user.model.compositePK;

import java.io.Serializable;
import lombok.Data;

@Data
public class PermissionPK implements Serializable{
    
    private String roleId;
    private String functionId;
}
