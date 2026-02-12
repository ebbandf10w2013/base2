package com.lealea.mdr.mdr_backend.user.repository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.lealea.mdr.mdr_backend.user.model.UserLoginHistoryModel;
@Repository
public interface UserLoginHistoryRepository extends JpaRepository<UserLoginHistoryModel, String>{
    
    @Query(value="SELECT loginDatetime FROM UserLoginHistoryModel WHERE userId = :id AND successful = true ORDER BY loginDatetime DESC LIMIT 1")
    LocalDateTime getRecentLoginDateTime(@Param("id") String userId);
}
