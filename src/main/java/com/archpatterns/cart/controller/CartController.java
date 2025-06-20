package com.archpatterns.cart.controller;

import com.archpatterns.cart.dto.CartCreatedResponse;
import com.archpatterns.cart.dto.CartItemDto;
import com.archpatterns.cart.dto.CartRequest;
import com.archpatterns.cart.dto.ErrorDto;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;


@RestController
@RequestMapping("cart")
@Tag(name = "Cart")
@RequiredArgsConstructor
public class CartController {
    //[x] Crear un carrito
    //[x] Listar items de un carrito
    //[x] Obtener un item
    //[] Incrementar la cantidad de un item
    //[] Decrementar la cantidad de un item
    //[] Agregar un item
    //[] Borrar un item
    //[] Hacer el checkout

    private final CartService cartService;

    @Operation(summary = "Servicio que crea un carrito y retorna su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CartCreatedResponse> createCart(@RequestBody CartRequest request) throws CartException {
        Long cartId = cartService.createCart(request);
        return ResponseEntity.ok(new CartCreatedResponse(cartId));
    }

    @Operation(summary = "Servicio que retorna todos los items del carrito del user solicitado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping(path = "/{userId}/items", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CartItemDto>> listItems(@PathVariable Long userId) throws CartException {
        return ResponseEntity.ok(cartService.listItems(userId));
    }

    @Operation(summary = "Servicio que retorna un item según su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping(path = "/{userId}/items/{itemId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CartItemDto> listItems(@PathVariable Long userId, @PathVariable Long itemId) throws CartException {
        return ResponseEntity.ok(cartService.getItem(userId,itemId));
    }
}
