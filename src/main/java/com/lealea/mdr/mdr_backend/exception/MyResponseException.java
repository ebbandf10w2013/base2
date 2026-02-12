package com.lealea.mdr.mdr_backend.exception;

import org.springframework.http.HttpStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
public class MyResponseException extends RuntimeException {
    
    private HttpStatus httpStatus;
    private String myMessage;

}
