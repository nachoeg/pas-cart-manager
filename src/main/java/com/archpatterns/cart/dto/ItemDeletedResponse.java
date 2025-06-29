package com.archpatterns.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Respuesta al agregar un item")
@Getter
@Setter
public class ItemDeletedResponse {

    @Schema(description = "Respuesta de la operación")
    private String mensaje;

    public ItemDeletedResponse(Long cartId) {
        this.mensaje = "Item eliminado para el carrito: " + cartId;

    }
}