package com.lealea.mdr.mdr_backend.user.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.user.model.UserAlterHistoryModel;

@Repository
public interface UserAlterHistoryRepository extends JpaRepository<UserAlterHistoryModel, Long>{
        
    @Query(value="SELECT pwdHash FROM UserAlterHistoryModel WHERE alterCode = 'PWD_CHG' AND userId = :id ORDER BY alterDatetime DESC LIMIT :num")
    List<String> getRecentPwdHash(@Param("num") int num, @Param("id") String id);

    
}
