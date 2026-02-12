package com.lealea.mdr.mdr_backend.annotation.validator;
import java.util.regex.Pattern;

import com.lealea.mdr.mdr_backend.annotation.NormalPKAllowChar;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NormalPKAllowCharValidator implements ConstraintValidator<NormalPKAllowChar, String> {

    // 只允許數字、大小字母
    private static final Pattern VALID_PATTERN = Pattern.compile("^[A-Za-z0-9]+$");
    Integer maxLength;

    @Override
    public boolean isValid(String normalPKString, ConstraintValidatorContext context) {

        if (normalPKString == null || normalPKString.trim().isEmpty()) return true;
        if (normalPKString.length() > maxLength) return true;
        return VALID_PATTERN.matcher(normalPKString).matches();
    }

    public void initialize(NormalPKAllowChar normalPKAllowChar) {
        maxLength = normalPKAllowChar.maxLength();
    }
}
