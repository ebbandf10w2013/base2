package com.lealea.mdr.mdr_backend.user.controller;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.other.model.dto.NormalResponseDTO;
import com.lealea.mdr.mdr_backend.security.VerifyPictureSession;
import com.lealea.mdr.mdr_backend.security.VerifyPictureUtil;
import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.model.databaseDistillModel.UserSaveDistillModel;
import com.lealea.mdr.mdr_backend.user.model.dto.LoginResponseDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.PwdChangeVerifyCodeEmailDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.RandomUUIDDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserIdDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserLoginDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserPwdChangeDTO;
import com.lealea.mdr.mdr_backend.user.model.systemParaEnum.UserAlterTypeEnum;
import com.lealea.mdr.mdr_backend.user.service.AccountService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/asset_system_backend")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    VerifyPictureSession verifyPictureSession;

    @PostMapping("/public/account/login")
    public ResponseEntity<?> login(@RequestBody UserLoginDTO body, HttpServletRequest request) {
        try {
            if (!accountService.codeVerify(body.getRandomUUID(), body.getVerifyCode())) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "驗證碼錯誤或失效");
            }
            LoginResponseDTO loginResponseDTO = accountService.login(body);
            if (!loginResponseDTO.getSuccessful()) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, loginResponseDTO.getMessage());
            }
            return ResponseEntity.ok().body(loginResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @PutMapping("/api/account/change-pwd")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> pwdChange(@RequestBody UserPwdChangeDTO body, HttpServletRequest request) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();    

        try {
            UserModel result = accountService.pwdChange(UserAlterTypeEnum.PASSWORD_CHANGE, body);
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "密碼變更失敗");
            }
            normalResponseDTO.setData(null);
            normalResponseDTO.setMessage("密碼變更成功");
            return ResponseEntity.ok().body(normalResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @PostMapping("/public/account/generate-verify-code")
    public ResponseEntity<String> generateVerifyCodeAndGetRandomUUID() {

        try {
            String randomUUID = UUID.randomUUID().toString();
            String verifyCode = VerifyPictureUtil.generateVerifyCode();
            verifyPictureSession.addSession(randomUUID, verifyCode);
            return ResponseEntity.ok().body(randomUUID);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @PostMapping("/public/account/generate-verify-picture")
    public ResponseEntity<String> generateVerifyPicture(HttpServletResponse response,
            @RequestBody RandomUUIDDTO body) {
        String verifyCode = verifyPictureSession.getVerifyCode(body.getRandomUUID());
        try {
            if (verifyCode == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "驗證碼不存在");
            }
            Object[] objs = VerifyPictureUtil.newBuilder()
                    .setWidth(180)
                    .setHeight(60)
                    .setLines(10)
                    .setFontSize(50)
                    .setTilt(true)
                    .setBackgroundColor(Color.LIGHT_GRAY)
                    .build()
                    .createImage(verifyCode);

            BufferedImage image = (BufferedImage) objs[1];
            response.setContentType("image/png");
            OutputStream os = response.getOutputStream();
            ImageIO.write(image, "png", os);
            os.close();
            return ResponseEntity.ok().build();
        } catch (MyResponseException e) {
            throw e;
        } catch (IOException e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/public/account/verify-code-email")
    public ResponseEntity<?> sendVerifyCodeEmail(@RequestBody UserIdDTO body) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            Boolean result = accountService.getUserAndSentVerifyCodeMail(body.getUserId());
            normalResponseDTO.setData(result);
            normalResponseDTO.setMessage("寄信成功" + "\n若未收到驗證信，請聯絡管理員重設密碼");
            return ResponseEntity.ok().body(normalResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @PostMapping("/public/account/verify-code-email/change-pwd")
    public ResponseEntity<?> pwdChangeVerifyCodeEmail(@RequestBody PwdChangeVerifyCodeEmailDTO body, HttpServletRequest request) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        String userId = body.getUserId();
        String newPassword = body.getNewPassword();
        String verifyCode = body.getVerifyCode();

        try {
            if (!accountService.confirmVerifyCode(userId, verifyCode)) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "信箱驗證碼錯誤");
            }
            UserModel result = accountService.pwdChange(UserAlterTypeEnum.PASSWORD_CHANGE, userId, newPassword);
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "密碼變更失敗");
            }
            normalResponseDTO.setData(null);
            normalResponseDTO.setMessage("密碼變更成功");
            return ResponseEntity.ok().body(normalResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @GetMapping("/api/account/info")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<?> currentUserInfo() {
        try {
            NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
            UserSaveDistillModel result = accountService.getCurrentUserInfo();
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "查無資訊");
            }
            normalResponseDTO.setMessage("查詢成功");
            normalResponseDTO.setData(result);
            return new ResponseEntity<>(normalResponseDTO, HttpStatus.OK);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }
}