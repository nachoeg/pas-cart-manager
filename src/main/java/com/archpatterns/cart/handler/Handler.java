package com.archpatterns.cart.handler;

import com.archpatterns.cart.dto.ErrorDto;
import com.archpatterns.cart.exceptions.CartException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class Handler {

    @ExceptionHandler(CartException.class)
    public ResponseEntity<ErrorDto> restClientError(CartException ex) {
        log.error("Handler Error: {} ", ex.getError().getMessage());
        return ResponseEntity.status(HttpStatus.valueOf(ex.getError().getCode())).body(ex.getError());
    }
}
