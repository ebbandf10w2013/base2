package com.lealea.mdr.mdr_backend.systemParameter.repository;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.systemParameter.Model.SysParaCodeModel;
import com.lealea.mdr.mdr_backend.systemParameter.Model.compositePK.SysParaCodePK;

@Repository
public interface SysParaCodeRepository extends JpaRepository<SysParaCodeModel, SysParaCodePK>{
    
    @Query(value = "SELECT s FROM SysParaCodeModel s WHERE type = :type AND startDate IS NOT NULL ORDER BY startDate DESC LIMIT 1")
    SysParaCodeModel getByTypeAndLatestStartDate (@Param("type") String type);

    @Query(value = "SELECT s FROM SysParaCodeModel s WHERE type = :type ORDER BY code")
    List<SysParaCodeModel> getByTypeOrderByCode (@Param("type") String type);    

    @Query(value = "SELECT s FROM SysParaCodeModel s WHERE type = :type ORDER BY startDate DESC")
    List<SysParaCodeModel> getByTypeOrderByStartDate (@Param("type") String type);  

    @Query(value = "SELECT s FROM SysParaCodeModel s WHERE type = :type AND startDate = :startDate")
    SysParaCodeModel getByTypeAndStartDate (@Param("type") String type, @Param("startDate") LocalDateTime startDate);

}
