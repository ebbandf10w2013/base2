package com.lealea.mdr.mdr_backend.security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.lealea.mdr.mdr_backend.user.repository.UserAlterHistoryRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PwdService implements PasswordEncoder {

    @Autowired
    private UserAlterHistoryRepository userAlterHistoryRepository;

    @Value("${RECENT_PWD_TIMES}")
    private Integer RECENT_PWD_TIMES;

    @Value("${PWD_VALIDITY_DAYS}")
    private Integer PWD_VALIDITY_DAYS;

    @Value("${JWT_SALT}")
    private static String SECRET_SALT;
    private static final String DEFAULT_ENCODING = "UTF-8";
    private static final char[] HEX_CHARS = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };

    private static final String UPPER_CASE_CHARS = "ABDEFGHJMNQRTUY";
    private static final String LOWER_CASE_CHARS = "abdefghjmnqrtuy";
    private static final String NUMBERS = "0123456789";
    private static final String SPECIAL_CHARS = "@#$%&";

    // 定義密碼特殊字元
    private static Boolean isSpecialChar(char ch) {
        String specialChars = "@#$%^&*";
        return specialChars.indexOf(ch) != -1;
    }

    private static String toHexString(byte[] input) {
        String result = "";
        for (int i = 0; i < input.length; i++) {
            result += HEX_CHARS[(input[i] >>> 4) & 0x0f];
            result += HEX_CHARS[(input[i]) & 0x0f];
        }
        return result;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        try {
            String trim = rawPassword.toString().trim() + SECRET_SALT;
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(trim.getBytes(DEFAULT_ENCODING));
            // return Base64.getEncoder().encodeToString(messageDigest.digest());
            return toHexString(messageDigest.digest());
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
        }
        return null;
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            if (rawPassword.toString().equals(encodedPassword)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
    }

    // 產生隨機密碼
    public static String generateRandomPwd() {
        try {
            SecureRandom random = new SecureRandom();
            StringBuffer sb = new StringBuffer();
                sb.append(UPPER_CASE_CHARS.charAt(random.nextInt(UPPER_CASE_CHARS.length())));
                sb.append(LOWER_CASE_CHARS.charAt(random.nextInt(LOWER_CASE_CHARS.length())));
                sb.append(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
                sb.append(SPECIAL_CHARS.charAt(random.nextInt(SPECIAL_CHARS.length())));

            String selectedChars = UPPER_CASE_CHARS + LOWER_CASE_CHARS + NUMBERS + SPECIAL_CHARS;
            for (int i = 0; i < 4; i++) {
                int randomIndex = random.nextInt(selectedChars.length());
                sb.append(selectedChars.charAt(randomIndex));
            }
            return sb.toString();
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
    }

    // 產生隨機驗證碼
    public static String generateRandomVerifyCode() {
        SecureRandom random = new SecureRandom();
        int verificationCode = 100000 + random.nextInt(900000);
        return String.valueOf(verificationCode);
    }

    // 密碼格式驗證
    public static Boolean pwdVerify(String userId, String password) {

        // 帳號密碼不得相同
        if (userId.equals(password)) {
            return false;
        }
        // 密碼長度需大於等於8，且小於等於30
        if (password.length() < 8 || password.length() > 30) {
            return false;
        }

        // 判斷密碼是否符合要求(數字、大寫字母、小寫字母和特殊符號中的至少3種)
        int count = 0;
        boolean hasDigit = false;
        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasSpecialChar = false;

        for (char ch : password.toCharArray()) {
            if (Character.isDigit(ch)) {
                hasDigit = true;
            } else if (Character.isUpperCase(ch)) {
                hasUpperCase = true;
            } else if (Character.isLowerCase(ch)) {
                hasLowerCase = true;
            } else if (isSpecialChar(ch)) {
                hasSpecialChar = true;
            }
        }
        if (hasDigit)
            count++;
        if (hasUpperCase)
            count++;
        if (hasLowerCase)
            count++;
        if (hasSpecialChar)
            count++;
        return count >= 3;
    }

    // 將密碼更新日期(Date)轉為過期日期(LocalDate)
    public LocalDate pwdExpiDate(Date pwdRefreshedDate) {
        try {
            if (pwdRefreshedDate != null) {
                LocalDate localDate = pwdRefreshedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate pwdExpiDate = localDate.plusDays(PWD_VALIDITY_DAYS);
                return pwdExpiDate;
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
        return null;
    }

    // 新密碼與近N次密碼是否重複
    public Boolean isPwdUsedRecently(String userId, String newPassword) {
        try {
            List<String> recentPwdHash = userAlterHistoryRepository.getRecentPwdHash(RECENT_PWD_TIMES,
                    userId);
            String newEncode = encode(newPassword);

            if (recentPwdHash != null && recentPwdHash.size() > 0) {
                for (String pwdHashString : recentPwdHash) {
                    if (pwdHashString.equals(newEncode)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
    }

    // 密碼是否到期
    public Boolean isPwdExpired(Date pwdRefreshedDate) {
        try {
            if (pwdRefreshedDate == null) {
                return false;
            }
            LocalDate localDate = pwdRefreshedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate pwdExpiDate = localDate.plusDays(PWD_VALIDITY_DAYS);
            LocalDate toDate = new Date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (pwdExpiDate.isBefore(toDate)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
    }

}
