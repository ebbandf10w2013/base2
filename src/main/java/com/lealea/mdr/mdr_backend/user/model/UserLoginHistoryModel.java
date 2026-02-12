package com.lealea.mdr.mdr_backend.user.model;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_login_history")
public class UserLoginHistoryModel {
    
    @Id
    @Column(name = "user_login_history_id")
    private String userLoginHistoryId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "successful")
    private Boolean successful;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "login_datetime")
    private LocalDateTime loginDatetime;
}
