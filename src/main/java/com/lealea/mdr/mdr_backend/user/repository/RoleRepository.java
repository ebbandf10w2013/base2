package com.lealea.mdr.mdr_backend.user.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.user.model.RoleModel;

@Repository
public interface RoleRepository extends JpaRepository<RoleModel, String>{ 

}
