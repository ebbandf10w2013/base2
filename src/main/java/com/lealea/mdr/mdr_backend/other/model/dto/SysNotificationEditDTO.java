package com.lealea.mdr.mdr_backend.other.model.dto;
import lombok.Data;

@Data
public class SysNotificationEditDTO {
    
    private String userId;
    private String notificationMessage;
    private String notificationType;
    private Boolean isResolved;
}
