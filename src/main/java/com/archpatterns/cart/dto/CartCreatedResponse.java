package com.archpatterns.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Respuesta al crear un carrito")
@Getter
@Setter
public class CartCreatedResponse {

    @Schema(description = "ID del carrito creado", example = "1")
    private Long cartId;

    public CartCreatedResponse(Long cartId) {
        this.cartId = cartId;
    }
}

