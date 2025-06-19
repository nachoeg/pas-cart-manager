package com.archpatterns.cart.dto;

import io.swagger.v3.oas.models.media.DateTimeSchema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDto {
    private Long cartitemId;
    private int quantity;
    private Long productId;
    private String productName;
    private Double price;
    private Long cartId;
    private DateTimeSchema timeStamp;
}
