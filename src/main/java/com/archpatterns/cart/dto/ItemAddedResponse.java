package com.archpatterns.cart.dto;

import com.archpatterns.cart.model.CartItem;
import com.archpatterns.cart.utils.Util;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Respuesta al agregar un item")
@Getter
@Setter
public class ItemAddedResponse {

    @Schema(description = "Respuesta de la operación")
    private String mensaje;
    private CartItemDto data;

    public ItemAddedResponse(CartItem item) {
        this.mensaje = "Item añadido correctamente: " + item.getId().toString();
        this.data = Util.convertToItemDto(item);
    }
}