package com.archpatterns.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddItemRequest {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    @Min(value = 1, message = "La cantidad debe ser mayor a cero")
    private int quantity;

    @NotNull(message = "El ID del producto es obligatorio")
    private Long productId;

    @NotNull(message = "El nombre del producto es obligatorio")
    private String productName;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a cero")
    private Double price;

}