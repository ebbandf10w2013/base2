package com.lealea.mdr.mdr_backend.user.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.lealea.mdr.mdr_backend.user.model.databaseDistillModel.UserSaveDistillModel;

public interface UserSaveDistillRepository extends JpaRepository<UserSaveDistillModel, String> {
    
}
