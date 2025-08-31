package com.example.bankcards.exception;

import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> methodArgumentNotValidException(MethodArgumentNotValidException methodArgumentNotValidException){
        Map<String, String> errors = new HashMap<>();
        methodArgumentNotValidException.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<?> cardNotFoundException(CardNotFoundException cardNotFoundException){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cardNotFoundException.getMessage());
    }

    @ExceptionHandler(InvalidAmountException.class)
    public ResponseEntity<?> invalidAmountException(InvalidAmountException invalidAmountException){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(invalidAmountException.getMessage());
    }

    @ExceptionHandler(NotEnoughMoneyException.class)
    public ResponseEntity<?> notEnoughMoneyException(NotEnoughMoneyException notEnoughMoneyException){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(notEnoughMoneyException.getMessage());
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<?> invalidPasswordException(InvalidPasswordException invalidPasswordException){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(invalidPasswordException.getMessage());
    }

    @ExceptionHandler(TokenIsMissingOrInvalid.class)
    public ResponseEntity<?> tokenIsMissingOrInvalid(TokenIsMissingOrInvalid tokenIsMissingOrInvalid){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(tokenIsMissingOrInvalid.getMessage());
    }

    @ExceptionHandler(SameAccountTransferException.class)
    public ResponseEntity<?> sameAccountTransferException(SameAccountTransferException sameAccountTransferException){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(sameAccountTransferException.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> userNotFoundException(UserNotFoundException userNotFoundException){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(userNotFoundException.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> exception(Exception exception){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(exception.getMessage());
    }


}
