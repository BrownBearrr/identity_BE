package com.bkav.demo_project.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    CUSTOMER_NOTFOUND(1001, "Customer not found", HttpStatus.BAD_REQUEST),
    CUSTOMERNAME_INVALID(1002 , "Customername must be least at {min} characters " , HttpStatus.BAD_REQUEST),
    INVALID_KEY(1003, "Invalid message key", HttpStatus.BAD_REQUEST),
    CUSTOMER_EXIXTED(1004 , "Customer has been existed" , HttpStatus.BAD_REQUEST) ,
    PASSWORD_INVALID(1005 , "Password must be least at {min} characters" , HttpStatus.BAD_REQUEST),
    UN_AUTHENTICATED(1006 , "Un authenticated" , HttpStatus.UNAUTHORIZED) ,
    ENDPOINT_NOTFOUND(1007 , "Endpoint not found" , HttpStatus.NOT_FOUND) ,
    METHOD_NOT_ALLOWED(1008 , "Method not allowed" , HttpStatus.METHOD_NOT_ALLOWED) ,
    ACCESS_DENIED(1009 , "You do not have permission to access" , HttpStatus.FORBIDDEN) ,
    ROLE_NOTFOUND(1010 , "Role not found" , HttpStatus.BAD_REQUEST) ,
    ;
    private int code;
    private String message;
    private HttpStatusCode statusCode;

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatusCode getStatusCode() {
        return statusCode;
    }

    ErrorCode(int code, String message, HttpStatusCode httpStatusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = httpStatusCode;
    }
}
