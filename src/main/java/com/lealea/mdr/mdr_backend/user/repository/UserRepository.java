package com.lealea.mdr.mdr_backend.user.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.user.model.UserModel;

@Repository
public interface UserRepository extends JpaRepository<UserModel, String>{
    
    @Query(value="SELECT u FROM UserModel u WHERE associationId = :associationId")
    List<UserModel> getByAssociationId(@Param("associationId") String associationId);

    @Query(value="SELECT u FROM UserModel u WHERE roleId = :roleId")
    List<UserModel> getByRoleId(@Param("roleId") String roleId);

}
