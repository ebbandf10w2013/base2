package com.lealea.mdr.mdr_backend.systemParameter.Model;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.lealea.mdr.mdr_backend.systemParameter.Model.compositePK.SysParaCodePK;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_para_code")
@IdClass(SysParaCodePK.class)
public class SysParaCodeModel {
    
    @Id
    @Column(name = "type")
    private String type;

    @Id
    @Column(name = "code")
    private String code;

    @Column(name = "name")
    private String name;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "folder_storage_id")
    private String folderStorageId;
}
