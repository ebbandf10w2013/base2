package com.lealea.mdr.mdr_backend.annotation.validator;
import java.util.regex.Pattern;

import com.lealea.mdr.mdr_backend.annotation.AssetIdentifierAllowChar;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AssetIdentifierAllowCharValidator implements ConstraintValidator<AssetIdentifierAllowChar, String> {

    // 只允許數字、大小字母、小括號、-、_、.
    private static final Pattern VALID_PATTERN = Pattern.compile("^[A-Za-z0-9()_.-]+$");
    Integer maxLength;

    @Override
    public boolean isValid(String assetIdentifierString, ConstraintValidatorContext context) {

        if (assetIdentifierString == null || assetIdentifierString.trim().isEmpty()) return true;
        if (assetIdentifierString.length() > maxLength) return true;
        return VALID_PATTERN.matcher(assetIdentifierString).matches();
    }

    public void initialize(AssetIdentifierAllowChar assetIdentifierAllowChar) {
        maxLength = assetIdentifierAllowChar.maxLength();
    }
}
