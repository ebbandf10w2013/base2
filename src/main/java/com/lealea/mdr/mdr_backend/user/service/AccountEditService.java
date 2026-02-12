package com.lealea.mdr.mdr_backend.user.service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.security.PwdService;
import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.model.dto.AccountAddDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.AccountEditDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserStateChangeDTO;
import com.lealea.mdr.mdr_backend.user.model.systemParaEnum.UserStateEnum;
import com.lealea.mdr.mdr_backend.user.repository.AssociationDetailsRepository;
import com.lealea.mdr.mdr_backend.user.repository.RoleRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AccountEditService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PwdService pwdService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AssociationDetailsRepository associationDetailsRepository;

    @Autowired
    private RoleRepository roleRepository;

    /**
     * 帳號註冊
     * 
     * @return UserModel
     */
    @Transactional(rollbackFor = Exception.class)
    public UserModel accountRegister(String userAlterType, AccountAddDTO accountAddDTO) throws Exception {

        String userId = accountAddDTO.getUserId().trim();
        String password = accountAddDTO.getPassword().trim();
        String roleId = accountAddDTO.getRoId();
        String associationId = accountAddDTO.getAssociationId();
        String userName = accountAddDTO.getUserName();
        String email = accountAddDTO.getEmail();
        Integer loginFailTimes = accountAddDTO.getLoginFailTimes();
        Boolean requirePwdRefresh = accountAddDTO.getRequirePwdRefresh();
        String userState = accountAddDTO.getUserState();

        if (accountService.isUserIdExist(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號重複");
        }
        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        if (!roleRepository.existsById(roleId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色不存在");
        }
        if (PwdService.pwdVerify(userId, password) != true) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "密碼格式錯誤");
        }

        String pwdHash = pwdService.encode(password);
        UserModel userModel = new UserModel();
        userModel.setUserId(userId);
        userModel.setRoleId(roleId);
        userModel.setAssociationId(associationId);
        userModel.setUserName(userName);
        userModel.setPwdHash(pwdHash);
        userModel.setLoginFailTimes(loginFailTimes);
        userModel.setRequirePwdRefresh(requirePwdRefresh);
        userModel.setPwdRefreshedDate(new Date());
        userModel.setUserState(userState);
        userModel.setEmail(email);
        UserModel result = userRepository.save(userModel);
        return result;
    }

    /**
     * 取得所有使用者
     * 
     * @return List<UserModel>
     */
    public List<UserModel> getAllUser() {
        try {
            List<UserModel> result = userRepository.findAll();
            if (result == null || result.size() == 0) {
                List<UserModel> blank = new ArrayList<>();
                return blank;
            } else {
                return result;
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
    }

    /**
     * 取得某會使用者
     * 
     * @return List<UserModel>
     */
    public List<UserModel> getUserByAssociationId(String associationId) throws Exception {
        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        List<UserModel> result = userRepository.getByAssociationId(associationId);
        if (result == null || result.size() == 0) {
            return new ArrayList<UserModel>();
        }
        return result;
    }

    /**
     * 編輯使用者資訊
     * 
     * @return UserModel
     */
    @Transactional(rollbackFor = Exception.class)
    public UserModel accountEdit(String userAlterType, AccountEditDTO accountEditDTO) throws Exception {

        String userId = accountEditDTO.getUserId();
        String associationId = accountEditDTO.getAssociationId();
        String roleId = accountEditDTO.getRoId();
        String userName = accountEditDTO.getUserName();
        String email = accountEditDTO.getEmail();

        if (!userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號不存在");
        }
        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        if (!roleRepository.existsById(roleId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色不存在");
        }

        UserModel userModel = userRepository.findById(userId).get();
        userModel.setAssociationId(associationId);
        userModel.setRoleId(roleId);
        userModel.setUserName(userName);
        userModel.setEmail(email);
        UserModel result = userRepository.save(userModel);
        return result;
    }

    /**
     * 改變使用者狀態
     * 
     * @return UserModel
     */
    @Transactional(rollbackFor = Exception.class)
    public UserModel stateSwitch(String userAlterType, UserStateChangeDTO dto) throws Exception {

        String userId = dto.getUserId();
        String userState = dto.getUserState();
        if (userState == null) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "必填資料不得為空");
        }
        if (userId == null || !userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號不存在");
        }
        UserModel userModel = userRepository.findById(userId).get();
        switch (userState) {
            case UserStateEnum.ENABLE:
                userModel.setUserState(UserStateEnum.ENABLE);
                userModel.setLoginFailTimes(0);
                break;
            case UserStateEnum.DISABLE:
                userModel.setUserState(UserStateEnum.DISABLE);
                break;
            case UserStateEnum.LOCKED:
                userModel.setUserState(UserStateEnum.LOCKED);
                break;
            default:
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "狀態碼不存在");
        }
        UserModel result = userRepository.save(userModel);
        return result;
    }

    /**
     * 管理員重設密碼
     * 
     * @return UserModel
     */
    @Transactional(rollbackFor = Exception.class)
    public UserModel pwdReset(String userAlterType, String userId, String newPassword) throws Exception {

        if (newPassword == null) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新密碼不得為空");
        }
        if (userId == null || !userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "帳號不存在");
        }
        if (!PwdService.pwdVerify(userId, newPassword)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "新密碼格式錯誤");
        }

        String encode = pwdService.encode(newPassword);
        UserModel userModel = userRepository.findById(userId).get();
        userModel.setPwdHash(encode);
        userModel.setRequirePwdRefresh(true);
        userModel.setPwdRefreshedDate(new Date());
        UserModel result = userRepository.save(userModel);
        return result;
    }

}