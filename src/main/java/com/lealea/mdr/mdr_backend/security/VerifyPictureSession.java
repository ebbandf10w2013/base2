package com.lealea.mdr.mdr_backend.security;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.lealea.mdr.mdr_backend.user.model.dto.VerifyCodeDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class VerifyPictureSession {

    private static VerifyPictureSession instance;
    private Map<String, VerifyCodeDTO> sessionMap;

    // 清除過期對象的時間間隔（單位：毫秒）
    private static final long CLEAR_EXPIRED_INTERVAL = 180000;

    // 過期時間（單位：分）
    private static final long EXPIRATION_TIME = 3;

    private VerifyPictureSession() {
        sessionMap = new HashMap<>();
    }

    public static synchronized VerifyPictureSession getInstance() {
        if (instance == null) {
            instance = new VerifyPictureSession();
        }
        return instance;
    }

    public void addSession(String sessionId, String verifyCode) {
        VerifyCodeDTO verifyPictureDTO = new VerifyCodeDTO();
        verifyPictureDTO.setVerifyCode(verifyCode);
        verifyPictureDTO.setGenerateTime(LocalDateTime.now());
        sessionMap.put(sessionId, verifyPictureDTO);
    }

    public String getVerifyCode(String sessionId) {
        try {
            VerifyCodeDTO verifyPictureDTO = sessionMap.get(sessionId);
            if (verifyPictureDTO == null) {
                return null;
            }
            String verifyCode = verifyPictureDTO.getVerifyCode();
            if (verifyCode == null) {
                return null;
            }
            return verifyCode;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
    }

    @Scheduled(fixedRate = CLEAR_EXPIRED_INTERVAL)
    public void autoClearExpiredObjects() {
        Iterator<Entry<String, VerifyCodeDTO>> iterator = sessionMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, VerifyCodeDTO> entry = iterator.next();
            VerifyCodeDTO verifyPictureDTO = entry.getValue();
            if (verifyPictureDTO != null
                    && verifyPictureDTO.getGenerateTime().plusMinutes(EXPIRATION_TIME).isBefore(LocalDateTime.now())) {
                iterator.remove();
            }
        }
        addSession("1234", "1234");
    }
}
