package com.lealea.mdr.mdr_backend.user.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.user.model.FunctionModel;

@Repository
public interface FunctionRepository extends JpaRepository<FunctionModel, String>{
    
    @Query(value="SELECT p FROM FunctionModel p GROUP BY functionGroupId ORDER BY sort")
    List<FunctionModel> getAllGpbFunctionGroupIdOdbSort();
}
