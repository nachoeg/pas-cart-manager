package com.archpatterns.cart.exceptions;

import com.archpatterns.cart.dto.ErrorDto;
import lombok.Getter;

@Getter
public class CartException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final transient ErrorDto error;

    public CartException(ErrorDto error) {
        this.error = error;
    }
}
