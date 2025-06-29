package com.archpatterns.cart.dto;

import com.archpatterns.cart.model.CartItem;
import com.archpatterns.cart.utils.Util;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Respuesta al actualizar la cantidad de un item")
@Getter
@Setter
public class ItemAmountUptatedResponse {

    @Schema(description = "Respuesta de la operación")
    private String mensaje;
    private CartItemDto data;

    public ItemAmountUptatedResponse(CartItem item) {
        this.mensaje = "Item con cantidad actualizada: " + item.getId().toString();
        this.data = Util.convertToItemDto(item);
    }
}