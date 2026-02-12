package com.lealea.mdr.mdr_backend.annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.lealea.mdr.mdr_backend.annotation.validator.DateFormatValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Constraint(validatedBy = DateFormatValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DateFormat {

    String message() default "日期格式錯誤";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
