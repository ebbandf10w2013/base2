package com.lealea.mdr.mdr_backend.user.model;
import java.util.Set;
import org.springframework.stereotype.Component;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "function_group")
public class FunctionGroupModel {
    
    @Id
    @Column(name = "function_group_id")
    private String functionGroupId;

    @Column(name = "function_group_name")
    private String functionGroupName;

    @Column(name = "sort")
    private Integer sort;

    @OneToMany
    @JoinColumn(name="function_group_id", referencedColumnName = "function_group_id",insertable = false,updatable = false )
    private Set<FunctionModel> functionModel; 
}
