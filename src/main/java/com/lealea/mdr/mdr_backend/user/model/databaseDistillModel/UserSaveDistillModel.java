package com.lealea.mdr.mdr_backend.user.model.databaseDistillModel;
import java.util.Date;

import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lealea.mdr.mdr_backend.user.model.RoleModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Component
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user", schema = "public")
public class UserSaveDistillModel {
    
    @Id
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "role_id")
    private String roleId;

    @Column(name = "login_fail_times")
    private Integer loginFailTimes;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "require_pwd_refresh")
    private Boolean requirePwdRefresh;

    @JsonFormat(timezone="GMT+8")
    @Column(name = "pwd_refreshed_date")
    private Date pwdRefreshedDate;

    @Column(name = "user_state")
    private String userState;

    @Column(name = "email")
    private String email;

    @ManyToOne
    @NotFound(action = NotFoundAction.IGNORE)
    @JoinColumn(name="role_id", referencedColumnName = "role_id",insertable = false,updatable = false)    
    private RoleModel roleModel;



}
