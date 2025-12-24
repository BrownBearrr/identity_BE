package com.bkav.demo_project.exception;

import com.bkav.demo_project.dto.response.ApiResponse;
import jakarta.validation.ConstraintViolation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import java.util.Map;
import java.util.Objects;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String MIN_ATTRIBUTE = "min";

    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse> handLingAppException(AppException e) {
        ApiResponse apiResponse = new ApiResponse() ;
        ErrorCode errorCode = e.getErrorCode() ;
        apiResponse.setCode(errorCode.getCode());
        apiResponse.setMessage(errorCode.getMessage());
        return ResponseEntity.status(errorCode.getStatusCode()).body(apiResponse) ;
    }


    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse> handlingValidation(MethodArgumentNotValidException e) {
        String enumKey = e.getFieldError().getDefaultMessage() ;
        ErrorCode errorCode = ErrorCode.INVALID_KEY ;
        Map<String, Object> attributes = null;
        try {
            errorCode = ErrorCode.valueOf(enumKey) ;

            var constraintViolation= e.getBindingResult().getAllErrors().getFirst().unwrap(ConstraintViolation.class) ;
            attributes =constraintViolation.getConstraintDescriptor().getAttributes() ;

        } catch (IllegalArgumentException exception) {

        }
        ApiResponse apiResponse = new ApiResponse() ;
        apiResponse.setCode(errorCode.getCode());
        apiResponse.setMessage(Objects.nonNull(attributes)
                ? mapAttribute(errorCode.getMessage(), attributes)
                : errorCode.getMessage()

        );
        return ResponseEntity.badRequest().body(apiResponse) ;

    }

    @ExceptionHandler(value = Exception.class)
    ResponseEntity<ApiResponse> handLingRuntimeException( RuntimeException exception) {
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setCode(ErrorCode.UNCATEGORIZED_EXCEPTION.getCode());
        apiResponse.setMessage(ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
        return ResponseEntity.badRequest().body(apiResponse);
    }

    @ExceptionHandler(value = NoHandlerFoundException.class)
    ResponseEntity<ApiResponse> handleNoHandlerFoundException (NoHandlerFoundException exception) {
        ApiResponse apiResponse = new ApiResponse() ;
        apiResponse.setCode(ErrorCode.ENDPOINT_NOTFOUND.getCode());
        apiResponse.setMessage(ErrorCode.ENDPOINT_NOTFOUND.getMessage());
        return ResponseEntity.badRequest().body(apiResponse) ;
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ApiResponse> handleMethodNotAllowed (HttpRequestMethodNotSupportedException exception) {
        ApiResponse apiResponse = new ApiResponse() ;
        apiResponse.setCode(ErrorCode.METHOD_NOT_ALLOWED.getCode());
        apiResponse.setMessage(ErrorCode.METHOD_NOT_ALLOWED.getMessage());
        return ResponseEntity.badRequest().body(apiResponse) ;
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse> handleAccesDenied (AccessDeniedException exception) {
        ApiResponse apiResponse = new ApiResponse() ;
        apiResponse.setCode(ErrorCode.ACCESS_DENIED.getCode());
        apiResponse.setMessage(ErrorCode.ACCESS_DENIED.getMessage());
        return ResponseEntity.badRequest().body(apiResponse) ;
    }

    private String mapAttribute(String messsage, Map<String, Object> attributes) {
        String minValue = String.valueOf(attributes.get(MIN_ATTRIBUTE));

        return messsage.replace("{" + MIN_ATTRIBUTE + "}", minValue);
    }
}
