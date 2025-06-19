package com.archpatterns.cart.utils;

import com.archpatterns.cart.dto.ErrorDto;
import com.archpatterns.cart.exceptions.CartException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;


@Slf4j
public class Util {
    public static CartException genericError(Exception ex) {
        log.error("Se produjo el siguiente error: {}", ex.getMessage());
        return new CartException(ErrorDto.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("Se produjo un error inesperado en la ejecucion del proceso")
                .detail(ex.getMessage())
                .localizedException(ex.getClass().getName() + ":" + ex.getCause())
                .build());
    }
}
