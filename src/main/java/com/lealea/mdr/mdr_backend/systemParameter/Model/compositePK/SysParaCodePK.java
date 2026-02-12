package com.lealea.mdr.mdr_backend.systemParameter.Model.compositePK;
import java.io.Serializable;
import lombok.Data;

@Data
public class SysParaCodePK implements Serializable{
    
    private String type;
    private String code;
}
