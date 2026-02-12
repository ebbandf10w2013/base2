package com.lealea.mdr.mdr_backend.user.model;
import org.springframework.stereotype.Component;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "function")
public class FunctionModel {

    @Id
    @Column(name = "function_id")
    private String functionId;

    @Column(name = "function_group_id")
    private String functionGroupId;

    @Column(name = "function_name")
    private String functionName;

    @Column(name = "url")
    private String url;

    @Column(name = "sort")
    private Integer sort;

}
