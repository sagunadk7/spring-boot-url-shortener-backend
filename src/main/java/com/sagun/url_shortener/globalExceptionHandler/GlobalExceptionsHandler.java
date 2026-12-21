package com.sagun.url_shortener.globalExceptionHandler;

import com.sagun.url_shortener.exceptions.EmailAlreadyExistsException;
import com.sagun.url_shortener.exceptions.UsernameAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionsHandler {

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    ProblemDetail handleUsername(UsernameAlreadyExistsException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    ProblemDetail handleUsername(EmailAlreadyExistsException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String , Object>> handleValidationException(MethodArgumentNotValidException exception){
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for(FieldError error: exception.getBindingResult().getFieldErrors()){
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> responseBody = new LinkedHashMap<>();
        responseBody.put("timeStamp", Instant.now());
        responseBody.put("status",HttpStatus.BAD_REQUEST.value());
        responseBody.put("errors",fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseBody);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleNullBody(HttpMessageNotReadableException exception){
        String message = (exception.getMessage() != null && exception.getMessage().startsWith("Required request body is missing"))
                ? "Request body is required and cannot be empty"
                : "Malformed JSON request";
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,message);
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException exception){

        LinkedHashMap<String, Object> responseBody = new LinkedHashMap<>();

        responseBody.put("timestamp",Instant.now());
        responseBody.put("status",HttpStatus.UNAUTHORIZED.value());
        responseBody.put("error","Unauthorized");
        responseBody.put("message",exception.getMessage());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseBody);

    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException exception){
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleIllegalArgument(AccessDeniedException exception){
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }


}
