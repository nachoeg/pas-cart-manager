package com.archpatterns.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Respuesta al realizar el checkout")
@Getter
@Setter
public class CheckoutResponse {

    @Schema(description = "Respuesta de la operación")
    private String mensaje;


    public CheckoutResponse(Long pedidoId) {
        this.mensaje = "Órdenes de entrega generadas para el pedido " + pedidoId;

    }
}