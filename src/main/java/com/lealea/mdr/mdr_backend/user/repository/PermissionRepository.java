package com.lealea.mdr.mdr_backend.user.repository;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.user.model.PermissionModel;
import com.lealea.mdr.mdr_backend.user.model.compositePK.PermissionPK;


@Repository
public interface PermissionRepository extends JpaRepository<PermissionModel, PermissionPK>{
    
    @Query(value="SELECT p FROM PermissionModel p WHERE roleId = :id")
    Set<PermissionModel> getPermissionSetByRoleId(@Param("id") String roleId);
    
    void deleteByRoleId(String roleId);



}
