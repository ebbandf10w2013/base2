package com.lealea.mdr.mdr_backend.user.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.lealea.mdr.mdr_backend.user.model.FunctionGroupModel;
@Repository
public interface FunctionGroupRepository extends JpaRepository<FunctionGroupModel, String>{
    
}
