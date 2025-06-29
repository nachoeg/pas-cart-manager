package com.archpatterns.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartRequest {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

}