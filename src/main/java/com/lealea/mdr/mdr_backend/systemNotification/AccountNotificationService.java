package com.lealea.mdr.mdr_backend.systemNotification;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lealea.mdr.mdr_backend.other.model.dto.SysNotificationEditDTO;
import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.model.systemParaEnum.UserStateEnum;
import com.lealea.mdr.mdr_backend.user.repository.dao.UserDAO;
import com.lealea.mdr.mdr_backend.util.mailSend.MailSendService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AccountNotificationService{

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private MailSendService mailSendService;

    @Autowired
    private SystemNotificationService systemNotificationService;

    /**
     * 寄出訊息通知信及新增訊息通知資料
     * 
     * @return void
     */
    public void sentMailAndAddSysNotification(String notificationMessage, String functionId){
        
        List<UserModel> userByFunctionId = userDAO.getUserByAssociationIdAndFunctionId(null, functionId);
        List<SysNotificationEditDTO> sysNotificationEditDTOList = new ArrayList<>();

        for (UserModel userModel : userByFunctionId) {
            try {
                if (UserStateEnum.DISABLE.equals(userModel.getUserState())) continue;
                
                SysNotificationEditDTO sysNotificationEditDTO = new SysNotificationEditDTO();
                sysNotificationEditDTO.setNotificationType("帳號異常");
                sysNotificationEditDTO.setNotificationMessage(notificationMessage);
                sysNotificationEditDTO.setUserId(userModel.getUserId());
                sysNotificationEditDTOList.add(sysNotificationEditDTO);
                String receiverEmail = userModel.getEmail();
                if (receiverEmail == null || "".equals(receiverEmail.trim())) continue;
                String htmlContent =  "<html>"
                                        + "<body>"
                                            + "<h3'>訊息通知</h3>" + "<p></p>"
                                            + "<span style='color:red'>" + sysNotificationEditDTO.getNotificationMessage()  + "</span>"
                                            + "<p>請勿回覆此郵件。</p>"
                                        + "</body>"
                                    + "</html>";
                mailSendService.mimeMessageHtmlSender("訊息通知", htmlContent, receiverEmail);
            } catch (Exception e) {
                log.error(e.getLocalizedMessage(), e);
                continue;
            }
        }
        systemNotificationService.addSysNotificationBatch(sysNotificationEditDTOList);
    }

    /**
     * 密碼將到期密碼將到期通知
     * 
     * @returnL void
     */
    public void pwdNeedRefreshSysNotification(String notificationMessage, String userId){

        SysNotificationEditDTO sysNotificationEditDTO = new SysNotificationEditDTO();
        sysNotificationEditDTO.setNotificationType("密碼將到期");
        sysNotificationEditDTO.setNotificationMessage(notificationMessage);
        sysNotificationEditDTO.setUserId(userId);
        systemNotificationService.addSysNotification(sysNotificationEditDTO);

    }
}
