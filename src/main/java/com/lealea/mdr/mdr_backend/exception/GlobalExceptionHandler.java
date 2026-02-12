package com.lealea.mdr.mdr_backend.exception;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.lealea.mdr.mdr_backend.other.model.dto.NormalResponseDTO;

import jakarta.validation.ConstraintViolationException;

@ControllerAdvice
public class GlobalExceptionHandler {

    // code = "-1"
    @ExceptionHandler(MyResponseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<NormalResponseDTO> handleValidationExceptions(MyResponseException e) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        normalResponseDTO.setCode("-1");
        normalResponseDTO.setMessage(e.getMyMessage());
        return ResponseEntity.badRequest().body(normalResponseDTO);
    }

    // code = "-1"
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<NormalResponseDTO> handleValidationExceptions(HttpMessageNotReadableException e) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        normalResponseDTO.setCode("-1");
        normalResponseDTO.setMessage("資料格式錯誤: " + e.getLocalizedMessage());
        return ResponseEntity.badRequest().body(normalResponseDTO);
    }

    // code = "-1"
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<NormalResponseDTO> handleValidationExceptions(MethodArgumentTypeMismatchException e) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        normalResponseDTO.setCode("-1");
        normalResponseDTO.setMessage("資料格式錯誤: " + e.getLocalizedMessage());
        return ResponseEntity.badRequest().body(normalResponseDTO);
    }

    // code = "-1"
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<NormalResponseDTO> handleValidationExceptions(MissingServletRequestParameterException e) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        normalResponseDTO.setCode("-1");
        normalResponseDTO.setMessage("資料格式錯誤: " + e.getLocalizedMessage());
        return ResponseEntity.badRequest().body(normalResponseDTO);
    }

    // code = "-2"
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<NormalResponseDTO> handleValidationExceptions(MethodArgumentNotValidException e) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        normalResponseDTO.setCode("-2");

        // 使用 LinkedHashMap 保持插入順序
        Map<String, String> errors = new LinkedHashMap<>();

        // 1. 取得錯誤並排序（按欄位名稱字母順序）
        List<FieldError> sortedErrors = e.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .collect(Collectors.toList());

        // 2. 按排序後順序插入 Map
        sortedErrors.forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        normalResponseDTO.setData(errors);
        return ResponseEntity.badRequest().body(normalResponseDTO);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<NormalResponseDTO> handleValidationExceptions(ConstraintViolationException e) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        normalResponseDTO.setCode("-2");

        // 使用 LinkedHashMap 保持插入順序
        Map<String, String> errors = new LinkedHashMap<>();

        // 1. 取得錯誤並排序（按欄位名稱字母順序），然後插入 Map
        e.getConstraintViolations().stream()
                .sorted(Comparator.comparing((jakarta.validation.ConstraintViolation<?> cv) -> cv.getPropertyPath().toString()))
                .forEach(cv -> {
                    String rawPath = cv.getPropertyPath().toString();
                    String key = rawPath;
                    int firstDot = rawPath.indexOf('.');
                    if (firstDot >= 0) {
                        // 去掉 method 名稱
                        key = rawPath.substring(firstDot + 1);
                    }
                    // 移除像 arg0. 這類的前綴（若存在）
                    key = key.replaceAll("^arg\\d+\\.", "");
                    // 移除陣列索引，例如 body[0] -> body
                    key = key.replaceAll("\\[\\d+\\]", "");
                    // 只保留最後一個欄位名稱（例如 body.some.nested.field -> field）
                    int lastDot = key.lastIndexOf('.');
                    if (lastDot >= 0) {
                        key = key.substring(lastDot + 1);
                    }
                    errors.put(key, cv.getMessage());
                });

        normalResponseDTO.setData(errors);
        return ResponseEntity.badRequest().body(normalResponseDTO);
    }
}
