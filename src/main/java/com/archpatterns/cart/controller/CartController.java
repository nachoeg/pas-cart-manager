package com.archpatterns.cart.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("cart")
@Tag(name = "Cart")
@RequiredArgsConstructor
public class CartController {
    //[] Crear un carrito
    //[] Listar items de un carrito
    //[] Obtener un item
    //[] Incrementar la cantidad de un item
    //[] Decrementar la cantidad de un item
    //[] Agregar un item
    //[] Borrar un item
    //[] Hacer el checkout



}
