package org.example.authservice.Exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<String> invalidCred(AuthenticationException ex){
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.valueOf(400));
    }
    @ExceptionHandler(TokenReuseException.class)
    public ResponseEntity<String> tokenReuse(TokenReuseException ex){
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.valueOf(401));
    }
}
