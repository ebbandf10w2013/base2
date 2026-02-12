package com.lealea.mdr.mdr_backend.exception;
import org.springframework.http.HttpStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class EdrPluginInvokeException extends RuntimeException {
    
    private HttpStatus httpStatus = HttpStatus.SERVICE_UNAVAILABLE;
    private String errorMessage;   

    public EdrPluginInvokeException(String errorMessage) {
        this.errorMessage = errorMessage;
    }
     
}
