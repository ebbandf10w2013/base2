package com.lealea.mdr.mdr_backend.systemNotification;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.other.model.SysNotificationModel;
import com.lealea.mdr.mdr_backend.other.model.dto.SysNotificationEditDTO;
import com.lealea.mdr.mdr_backend.other.model.dto.queryCon.SysNotificationQueryConDTO;
import com.lealea.mdr.mdr_backend.other.repository.SysNotificationRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;


@Service
public class SystemNotificationService {
    
    @Autowired
    private SysNotificationRepository sysNotificationRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 新增系統通知訊息
     * 
     * @return SysNotificationModel
     */
    public SysNotificationModel addSysNotification(SysNotificationEditDTO sysNotificationEditDTO){

        LocalDateTime notificationDatetime = LocalDateTime.now();
        
        SysNotificationModel sysNotificationModel = new SysNotificationModel();
        sysNotificationModel.setUserId(sysNotificationEditDTO.getUserId());
        sysNotificationModel.setNotificationMessage(sysNotificationEditDTO.getNotificationMessage());
        sysNotificationModel.setNotificationType(sysNotificationEditDTO.getNotificationType());
        sysNotificationModel.setNotificationDatetime(notificationDatetime);
        sysNotificationModel.setIsResolved(false);
        SysNotificationModel result = sysNotificationRepository.save(sysNotificationModel);
        return result;
    }

    /**
     * 批次新增系統通知訊息
     * 
     * @return SysNotificationModel
     */
    public List<SysNotificationModel> addSysNotificationBatch(List<SysNotificationEditDTO> sysNotificationEditDTOList){

        LocalDateTime notificationDatetime = LocalDateTime.now();
        List<SysNotificationModel> result = new ArrayList<>();

        for (SysNotificationEditDTO sysNotificationEditDTO : sysNotificationEditDTOList) {
            SysNotificationModel sysNotificationModel = new SysNotificationModel();
            sysNotificationModel.setUserId(sysNotificationEditDTO.getUserId());
            sysNotificationModel.setNotificationMessage(sysNotificationEditDTO.getNotificationMessage());
            sysNotificationModel.setNotificationType(sysNotificationEditDTO.getNotificationType());
            sysNotificationModel.setNotificationDatetime(notificationDatetime);
            sysNotificationModel.setIsResolved(false);
            result.add(sysNotificationModel);
        }
        result = sysNotificationRepository.saveAll(result);
        return result;
    }

    /**
     * 設定訊息通知已處理
     * 
     * @return List<SysNotificationModel>
     */
    public List<SysNotificationModel> setSysNotificationResolved(List<Long> sysNotificationIdList) throws Exception {

        List<SysNotificationModel> sysNotificationList = sysNotificationRepository.findAllById(sysNotificationIdList);
        for (SysNotificationModel sysNotificationModel : sysNotificationList) {
            sysNotificationModel.setIsResolved(true);
        }
        List<SysNotificationModel> result = sysNotificationRepository.saveAll(sysNotificationList);
        return result;
    }

    /**
     * 取得某使用者近N天的訊息通知
     * 
     * @return List<SysNotificationModel>
     */
    public List<SysNotificationModel> getSysNotification(SysNotificationQueryConDTO sysNotificationQueryConDTO) throws Exception {

        String userId = sysNotificationQueryConDTO.getUserId();
        Integer recentDays = sysNotificationQueryConDTO.getRecentDays();
        if (!userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "使用者不存在");
        }
        LocalDateTime afterDate = LocalDate.now().atStartOfDay().minusDays(recentDays);
        List<SysNotificationModel> result = sysNotificationRepository.findByUserIdAndAfterDate(userId, afterDate);
        return result;
    }
}
