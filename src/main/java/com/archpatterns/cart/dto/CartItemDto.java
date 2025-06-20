package com.archpatterns.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDto {
    private Long cartItemId;
    private int quantity;
    private Long productId;
    private String productName;
    private Double price;
    private Long cartId;
    private LocalDate timeStamp;
}
