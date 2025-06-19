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
public class CartDto {
    private Long cartId;
    private DateTimeSchema creationTimeStamp;
}
