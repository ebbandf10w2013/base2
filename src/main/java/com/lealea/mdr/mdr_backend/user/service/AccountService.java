package com.lealea.mdr.mdr_backend.user.service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.security.ForgetPwdSession;
import com.lealea.mdr.mdr_backend.security.JwtService;
import com.lealea.mdr.mdr_backend.security.PwdService;
import com.lealea.mdr.mdr_backend.security.UserDetailsServiceImpl;
import com.lealea.mdr.mdr_backend.security.VerifyPictureSession;
import com.lealea.mdr.mdr_backend.systemNotification.AccountNotificationService;
import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.model.databaseDistillModel.UserSaveDistillModel;
import com.lealea.mdr.mdr_backend.user.model.dto.LoginResponseDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserLoginDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserPwdChangeDTO;
import com.lealea.mdr.mdr_backend.user.model.systemParaEnum.FunctionIdEnum;
import com.lealea.mdr.mdr_backend.user.model.systemParaEnum.UserStateEnum;
import com.lealea.mdr.mdr_backend.user.repository.UserAlterHistoryRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserLoginHistoryRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserSaveDistillRepository;
import com.lealea.mdr.mdr_backend.util.mailSend.MailSendService;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Data
public class AccountService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PwdService pwdService;

    @Autowired
    private UserAlterHistoryRepository userAlterHistoryRepository;

    @Autowired
    private UserLoginHistoryRepository userLoginHistoryRepository;

    @Autowired
    private VerifyPictureSession verifyPictureSession;

    @Autowired
    private ForgetPwdSession forgetPwdSession;
    
    @Autowired
    private MailSendService mailSendService;

    @Autowired
    private AccountNotificationService accountNotificationService;

    @Autowired
    private UserSaveDistillRepository userSaveDistillRepository;


    // @Value("${FILE_UPLOAD_ROOT}")
    // private String FILE_UPLOAD_ROOT;

    @Value("${LOGIN_FAIL_TIMES_CEILING}")
    private Integer LOGIN_FAIL_TIMES_CEILING;

    @Value("${RECENT_PWD_TIMES}")
    private Integer RECENT_PWD_TIMES;

    /**
     * 登入並取得JWT(舊版 未使用)
     * 
     * @return LoginResponseDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginResponseDTO login(String userId, String password, LoginResponseDTO loginResponseDTO){

        // 帳號不存在
        if (!userRepository.existsById(userId)) {
            loginResponseDTO.setUserId(null);
            loginResponseDTO.setMessage("帳號不存在");
            loginResponseDTO.setSuccessful(false);
            return loginResponseDTO;
        }
        loginResponseDTO.setUserId(userId);
        UserModel userModel = userRepository.findById(userId).get();
        String state = userModel.getUserState();

        // 如果帳號狀態非啟用，則無法登入
        if (!UserStateEnum.ENABLE.equals(state.trim())) {
            loginResponseDTO.setMessage("帳號非啟用狀態");
            loginResponseDTO.setSuccessful(false);
            return loginResponseDTO;
        }
        String encode = pwdService.encode(password);
        String pwdHash = userModel.getPwdHash();
        LocalDate pwdExpiDate = pwdService.pwdExpiDate(userModel.getPwdRefreshedDate());

        // 如果密碼錯誤，則增加登入失敗次數
        if (!pwdService.matches(pwdHash, encode)) {

            Integer loginFailTimes = userModel.getLoginFailTimes();
            loginFailTimes++;

            // 達到錯誤次數上限，帳號鎖定
            if (loginFailTimes >= LOGIN_FAIL_TIMES_CEILING) {
                userModel.setLoginFailTimes(loginFailTimes);
                userModel.setUserState(UserStateEnum.LOCKED);
                userRepository.save(userModel);

                // 通知具帳號管理權限之使用者
                String message = "帳號:" + userModel.getUserId() + " 連續登入失敗次數達" + LOGIN_FAIL_TIMES_CEILING + "次，帳號已鎖定";
                accountNotificationService.sentMailAndAddSysNotification(message, FunctionIdEnum.USER_MANAGEMENT);

            } else {
                userModel.setLoginFailTimes(loginFailTimes);
                userRepository.save(userModel);
            }
            loginResponseDTO.setMessage("登入失敗");
            loginResponseDTO.setSuccessful(false);
            return loginResponseDTO;
        }

        // 如果密碼已過期或需修改密碼，則登入後需修改密碼
        if (pwdService.isPwdExpired(userModel.getPwdRefreshedDate()) || userModel.getRequirePwdRefresh()) {
            userModel.setRequirePwdRefresh(true);
            userModel.setLoginFailTimes(0);
            loginResponseDTO.setRequirePwdRefresh(true);
            loginResponseDTO.setMessage("需立即修改密碼");
            userRepository.save(userModel);
        }

        // 如果無須修改密碼，則正常登入
        if (!userModel.getRequirePwdRefresh()) {
            userModel.setLoginFailTimes(0);
            loginResponseDTO.setRequirePwdRefresh(false);
            loginResponseDTO.setMessage("登入成功");
            userRepository.save(userModel);

            // 通知密碼將到期
            LocalDate nowDate = LocalDate.now();
            long daysBetween = ChronoUnit.DAYS.between(nowDate, pwdExpiDate);
            Integer daysDifference = Math.max((int) daysBetween, 0);
            if (daysDifference <= 15) {
                accountNotificationService.pwdNeedRefreshSysNotification("您的密碼將於" + daysDifference + "天後到期", userId);
            }
        }

        String jwtToken = jwtService.generateJwtToken(userDetailsServiceImpl.loadUserByUsername(userId));
        loginResponseDTO.setRecentLoginDateTime(userLoginHistoryRepository.getRecentLoginDateTime(userId));
        loginResponseDTO.setPwdExpiDate(pwdExpiDate);
        loginResponseDTO.setUserName(userModel.getUserName());
        loginResponseDTO.setJwt(jwtToken);
        loginResponseDTO.setSuccessful(true);
        return loginResponseDTO;
    }

    /**
     * 登入並取得JWT(新版 目前使用)
     * 
     * @return LoginResponseDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginResponseDTO login(UserLoginDTO loginDTO){
        
        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        String userId = loginDTO.getUserId();
        String password = loginDTO.getPassword();

        // 帳號不存在
        if (userId == null || !userRepository.existsById(userId)) {
            loginResponseDTO.setUserId(null);
            loginResponseDTO.setMessage("登入失敗");
            loginResponseDTO.setSuccessful(false);
            return loginResponseDTO;
        }
        
        UserModel userModel = userRepository.findById(userId).get();
        String state = userModel.getUserState();

        // 如果帳號狀態非啟用，則無法登入
        if (!UserStateEnum.ENABLE.equals(state.trim())) {
            loginResponseDTO.setUserId(userId);
            loginResponseDTO.setMessage("帳號非啟用狀態");
            loginResponseDTO.setSuccessful(false);
            return loginResponseDTO;
        }

        String encode = pwdService.encode(password);
        String pwdHash = userModel.getPwdHash();
        LocalDate pwdExpiDate = pwdService.pwdExpiDate(userModel.getPwdRefreshedDate());

        // 如果密碼錯誤，則增加登入失敗次數
        if (!pwdService.matches(pwdHash, encode)) {

            Integer loginFailTimes = userModel.getLoginFailTimes();
            loginFailTimes++;

            // 達到錯誤次數上限，帳號鎖定
            if (loginFailTimes >= LOGIN_FAIL_TIMES_CEILING) {
                userModel.setLoginFailTimes(loginFailTimes);
                userModel.setUserState(UserStateEnum.LOCKED);
                userRepository.save(userModel);

                // 通知具帳號管理權限之使用者
                try {
                    String message = "帳號:" + userModel.getUserId() + " 連續登入失敗次數達" + LOGIN_FAIL_TIMES_CEILING + "次，帳號已鎖定";
                    accountNotificationService.sentMailAndAddSysNotification(message, FunctionIdEnum.USER_MANAGEMENT);
                } catch (Exception e) {
                    log.error(e.getLocalizedMessage(), e);
                }

            } else {
                userModel.setLoginFailTimes(loginFailTimes);
                userRepository.save(userModel);
            }
            loginResponseDTO.setUserId(userId);
            loginResponseDTO.setMessage("登入失敗");
            loginResponseDTO.setSuccessful(false);
            return loginResponseDTO;
        }

        // 如果密碼已過期或需修改密碼，則登入後需修改密碼
        if (pwdService.isPwdExpired(userModel.getPwdRefreshedDate()) || userModel.getRequirePwdRefresh()) {
            userModel.setRequirePwdRefresh(true);
            userModel.setLoginFailTimes(0);
            userRepository.save(userModel);

            loginResponseDTO.setMessage("需立即修改密碼");
            loginResponseDTO.setRequirePwdRefresh(true);
        }

        // 如果無須修改密碼，則正常登入
        if (!userModel.getRequirePwdRefresh()) {
            userModel.setLoginFailTimes(0);
            loginResponseDTO.setRequirePwdRefresh(false);
            loginResponseDTO.setMessage("登入成功");
            userRepository.save(userModel);

            // 通知密碼將到期
            try {
                if (pwdExpiDate != null) {
                    long daysBetween = ChronoUnit.DAYS.between(LocalDate.now(), pwdExpiDate);
                    Integer daysDifference = Math.max((int) daysBetween, 0);
                    if (daysDifference <= 15) {
                        accountNotificationService.pwdNeedRefreshSysNotification("您的密碼將於" + daysDifference + "天後到期", userId);
                    }
                }
            } catch (Exception e) {
                log.error(e.getLocalizedMessage(), e);
            }
        }

        String jwtToken = jwtService.generateJwtToken(userDetailsServiceImpl.loadUserByUsername(userId));
        loginResponseDTO.setJwt(jwtToken);
        loginResponseDTO.setRecentLoginDateTime(userLoginHistoryRepository.getRecentLoginDateTime(userId));
        loginResponseDTO.setPwdExpiDate(pwdExpiDate);
        loginResponseDTO.setUserId(userId);
        loginResponseDTO.setUserName(userModel.getUserName());
        loginResponseDTO.setSuccessful(true);
        return loginResponseDTO;
    }

    /**
     * 密碼變更
     * 
     * @return UserModel
     */
    @Transactional(rollbackFor = Exception.class)
    public UserModel pwdChange(String userAlterType, UserPwdChangeDTO dto) throws Exception {

        String userId = dto.getUserId();
        String oldPassword = dto.getOldPassword();
        String newPassword = dto.getNewPassword();

        if (userId == null || oldPassword == null || newPassword == null) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "必填資料不得為空");
        }
        if (!userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號不存在");
        }
        if (oldPassword.equals(newPassword)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新舊密碼不得相同");
        }
        if (!PwdService.pwdVerify(userId, newPassword)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新密碼格式錯誤");
        }
        UserModel userModel = userRepository.findById(userId).get();
        String encode = pwdService.encode(oldPassword);
        String pwdHash = userModel.getPwdHash();

        if (!pwdService.matches(pwdHash, encode)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "舊密碼錯誤");
        }
        if (pwdService.isPwdUsedRecently(userId, newPassword)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新密碼與近" + RECENT_PWD_TIMES + "次密碼重複");
        }
        String newEncode = pwdService.encode(newPassword);
        userModel.setPwdHash(newEncode);
        userModel.setRequirePwdRefresh(false);
        userModel.setPwdRefreshedDate(new Date());
        UserModel result = userRepository.save(userModel);
        return result;
    }

    /**
     * 密碼變更(信箱驗證)
     * 
     * @return UserModel
     */
    @Transactional(rollbackFor = Exception.class)
    public UserModel pwdChange(String userAlterType, String userId, String newPassword) throws Exception {

        if (userId == null || newPassword == null) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "必填資料不得為空");
        }
        if (!userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號不存在");
        }
        if (!PwdService.pwdVerify(userId, newPassword)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新密碼格式錯誤");
        }
        UserModel userModel = userRepository.findById(userId).get();
        if (pwdService.isPwdUsedRecently(userId, newPassword)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新密碼與近" + RECENT_PWD_TIMES + "次密碼重複");
        }
        String newEncode = pwdService.encode(newPassword);
        userModel.setPwdHash(newEncode);
        userModel.setRequirePwdRefresh(false);
        userModel.setPwdRefreshedDate(new Date());
        userRepository.save(userModel);
        return userModel;
    }

    /**
     * 比對sessionId對應的驗證碼 和 輸入的驗證碼是否相同
     * 
     * @return Boolean
     */
    public Boolean codeVerify(String sessionId, String inputVerifyCode) {
        try {
            if (sessionId != null && inputVerifyCode != null) {
                String verifyCode = verifyPictureSession.getVerifyCode(sessionId);
                if (verifyCode != null && inputVerifyCode.equals(verifyCode)) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
        return false;
    }

    /**
     * 帳號是否已存在
     * 
     * @return Boolean
     */
    public boolean isUserIdExist(String userId) {
        try {
            boolean existsById = userRepository.existsById(userId);
            return existsById;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
    }

    /**
     * 根據userId找出使用者
     * 
     * @return UserModel
     */
    public UserModel findByUserId(String userId) {
        try {
            if (isUserIdExist(userId)) {
                return userRepository.findById(userId).get();
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
        return null;
    }

    /**
     * 找出當前使用者資訊
     * 
     * @return UserModel
     */
    public UserSaveDistillModel getCurrentUserInfo() {
        try {
            String userId = new JwtService().getUserDetails().getUsername();
            if (!userSaveDistillRepository.existsById(userId)) {
                return null;
            }
            UserSaveDistillModel userModel = userSaveDistillRepository.findById(userId).get();
            return userModel;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
    }

    /**
     * 產生並寄出信箱驗證碼
     * 
     * @return Boolean
     */
    public Boolean getUserAndSentVerifyCodeMail(String userId) throws Exception {
        UserModel userModel = findByUserId(userId);
        String receiverEmail = Optional.ofNullable(userModel)
                .map(UserModel::getEmail)
                .orElse(null);
        String userState = Optional.ofNullable(userModel)
                .map(UserModel::getUserState)
                .orElse(null);
        if (receiverEmail == null || "".equals(receiverEmail.trim())) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "無法寄出驗證信，請聯絡管理員重設密碼");
        }
        if (!UserStateEnum.ENABLE.equals(userState)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號非啟用狀態");
        }
        try {
            String verifyCode = PwdService.generateRandomVerifyCode();
            forgetPwdSession.addSession(userId, verifyCode);
            String htmlContent =  "<html>"
                                    + "<body>"
                                        + "<h3'>忘記密碼-驗證信</h3>" + "<p></p>"
                                        + "<span>驗證碼: </span>" + "<span style='color:red'>" + verifyCode + "</span>" + "<span>  (15分鐘內有效)</span>" +"\n"
                                        + "<p>請勿回覆此郵件。</p>"
                                    + "</body>"
                                + "</html>";
            mailSendService.mimeMessageHtmlSender("忘記密碼-驗證信", htmlContent, receiverEmail);
            return true;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "無法寄出驗證信，請聯絡管理員重設密碼");
        }
    }

    /**
     * 驗證信箱驗證碼
     * 
     * @return Boolean
     */
    public Boolean confirmVerifyCode(String userId, String verifyCode) throws Exception {

        try {
            if (userId != null && verifyCode != null) {
                String rightVerifyCode = forgetPwdSession.getVerifyCode(userId);
                if (verifyCode.equals(rightVerifyCode)) {
                    return true;
                }               
            }

        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
        return false;
    }


}