package com.lealea.mdr.mdr_backend.user.model;
import org.springframework.stereotype.Component;

import com.lealea.mdr.mdr_backend.user.model.compositePK.PermissionPK;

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
@Table(name = "permission")
@IdClass(PermissionPK.class)
public class PermissionModel {
    
    @Id
    @Column(name = "role_id")
    private String roleId;

    @Id
    @Column(name = "function_id")
    private String functionId;


}
