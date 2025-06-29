package com.archpatterns.cart.dto;

import com.archpatterns.cart.model.CartItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryRequest {

    private List<CartItem> items;

}