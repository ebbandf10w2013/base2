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
@Table(name = "association_details")
public class AssociationDetailsModel {
    
    @Id
    @Column(name = "association_id")
    private String associationId;

    @Column(name = "association_name")
    private String associationName;

    @Column(name = "enable")
    private String enable;

    @Column(name = "sort")
    private Integer sort;

    @Column(name = "business_id")
    private String businessId;

    @Column(name = "tel")
    private String tel;

    @Column(name = "city")
    private String city;

    @Column(name = "district")
    private String district;

    @Column(name = "zip_code")
    private String zipCode;

    @Column(name = "address")
    private String address;

    @Column(name = "committee_chair_name")
    private String committeeChairName;

    @Column(name = "tax_num")
    private String taxNum;

    @Column(name = "association_prefix")
    private String associationPrefix;


}
