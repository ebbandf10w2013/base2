package com.lealea.mdr.mdr_backend.util;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class VerifyUtil {
    private static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile(
            "[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?");

    // 驗證Email格式
    public static Boolean emailFormatVerify(String email) {
        try {
            String lowerCaseEmail = email.toLowerCase();
            Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(lowerCaseEmail);
            boolean result = matcher.matches();
            return result;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
    }

    // 驗證身分證字號格式
    public static Boolean taiwanIdVerify(String id) {
        if (id == null || id.length() != 10) {
            return false;
        }
        char firstChar = id.charAt(0);
        if (!Character.isLetter(firstChar) || !Character.isUpperCase(firstChar)) {
            return false;
        }
        for (int i = 1; i < 10; i++) {
            if (!Character.isDigit(id.charAt(i))) {
                return false;
            }
        }
        final int[] letterMapping = {
                10, 11, 12, 13, 14, 15, 16, 17, 34, 18,
                19, 20, 21, 22, 35, 23, 24, 25, 26, 27,
                28, 29, 32, 30, 31, 33
        };
        int letterIndex = firstChar - 'A';
        int mappedNumber = letterMapping[letterIndex];
        int n1 = mappedNumber / 10;
        int n2 = mappedNumber % 10;
        int sum = n1 + n2 * 9;
        for (int i = 1; i <= 8; i++) {
            sum += Character.getNumericValue(id.charAt(i)) * (9 - i);
        }
        sum += Character.getNumericValue(id.charAt(9));
        return sum % 10 == 0;
    }

    // 驗證統一編號格式
    public static Boolean taiwanCompanyIdVerify(String id) {
        if (id == null || id.length() != 8) {
            return false;
        }
        for (int i = 0; i < 8; i++) {
            if (!Character.isDigit(id.charAt(i))) {
                return false;
            }
        }
        final int[] weights = { 1, 2, 1, 2, 1, 2, 4, 1 };
        int sum = 0;
        for (int i = 0; i < 8; i++) {
            int digit = Character.getNumericValue(id.charAt(i));
            if (i == 6 && digit == 7) {
                sum += 0;
            } else {
                int weightedValue = digit * weights[i];
                sum += weightedValue / 10 + weightedValue % 10;
            }
        }
        boolean isValid = (sum % 5 == 0) || (id.charAt(6) == '7' && (sum + 1) % 5 == 0);
        return isValid;
    }


}
