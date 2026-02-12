package com.lealea.mdr.mdr_backend.user.model;
import java.time.LocalDateTime;
import java.util.Date;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
@Table(name = "user_alter_history")
public class UserAlterHistoryModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_alter_history_id")
    private Long userAlterHistoryId;

    @Column(name = "alter_datetime")
    private LocalDateTime alterDatetime;

    @Column(name = "alter_code")
    private String alterCode;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "pwd_hash")
    private String pwdHash;

    @Column(name = "role_id")
    private String roleId;

    @Column(name = "login_fail_times")
    private Integer loginFailTimes;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "require_pwd_refresh")
    private Boolean requirePwdRefresh;

    @Column(name = "association_id")
    private String associationId;

    @JsonFormat(timezone = "GMT+8")
    @Column(name = "pwd_refreshed_date")
    private Date pwdRefreshedDate;

    @Column(name = "user_state")
    private String userState;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "email")
    private String email;

    @Column(name = "alter_by_user_id")
    private String alterByUserId;

}
