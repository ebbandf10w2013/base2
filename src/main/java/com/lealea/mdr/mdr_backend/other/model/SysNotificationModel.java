package com.lealea.mdr.mdr_backend.other.model;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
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
@Table(name = "sys_notification")
public class SysNotificationModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sys_notification_id")
    private Long sysNotificationId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "notification_message")
    private String notificationMessage;

    @Column(name = "notification_type")
    private String notificationType;

    @Column(name = "notification_datetime")
    private LocalDateTime notificationDatetime;

    @Column(name = "is_resolved")
    private Boolean isResolved;

}
