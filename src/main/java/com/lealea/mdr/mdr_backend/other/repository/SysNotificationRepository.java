package com.lealea.mdr.mdr_backend.other.repository;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.other.model.SysNotificationModel;

@Repository
public interface SysNotificationRepository extends JpaRepository<SysNotificationModel, Long>{
    
    @Query(value = "SELECT s FROM SysNotificationModel s WHERE userId = :id AND notificationDatetime >= :afterDate ORDER BY notificationDatetime DESC")
    List<SysNotificationModel> findByUserIdAndAfterDate (@Param("id") String userId, @Param("afterDate") LocalDateTime afterDate);
}
