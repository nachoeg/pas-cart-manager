package com.archpatterns.cart.controller;

import com.archpatterns.cart.dto.*;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.CartItem;
import com.archpatterns.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/cart-manager/api/cart")
@Tag(name = "Cart")
@RequiredArgsConstructor
public class CartController {
    //[X] Crear un carrito
    //[X] Listar items de un carrito
    //[X] Obtener un item
    //[X] Incrementar la cantidad de un item
    //[X] Decrementar la cantidad de un item
    //[X] Agregar un item
    //[X] Borrar un item
    //[X] Hacer el checkout

    private final CartService cartService;

    @Operation(summary = "Servicio que crea un carrito y retorna su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CartCreatedResponse> createCart(@RequestBody CartRequest request, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        Long cartId = cartService.createCart(request, token);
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
    public ResponseEntity<List<CartItemDto>> listItems(@PathVariable Long userId,@RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        return ResponseEntity.ok(cartService.listItems(userId,token));
    }

    @Operation(summary = "Servicio que retorna un item según su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping(path = "/items/{itemId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CartItemDto> getItem(@PathVariable Long itemId, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        return ResponseEntity.ok(cartService.getItem(itemId, token));
    }

    @Operation(summary = "Servicio que incrementa en 1 la cantidad de un item según su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "/items/{itemId}/quantity-increment", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ItemAmountUptatedResponse> increaseAmount(@PathVariable Long itemId, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        CartItem item = cartService.increaseAmount(itemId,token);
        return ResponseEntity.ok(new ItemAmountUptatedResponse(item));
    }

    @Operation(summary = "Servicio que decrementa en 1 la cantidad de un item según su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "/items/{itemId}/quantity-decrement", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ItemAmountUptatedResponse> decreaseAmount(@PathVariable Long itemId, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        CartItem item = cartService.decreaseAmount(itemId, token);
        return ResponseEntity.ok(new ItemAmountUptatedResponse(item));
    }

    @Operation(summary = "Servicio que agrega un item a un carrito")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "/{userId}/items", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ItemAddedResponse> addItem(@PathVariable Long userId, @Valid @RequestBody AddItemRequest itemRequest, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        CartItem item = cartService.addItem(userId, itemRequest, token);
        return ResponseEntity.ok(new ItemAddedResponse(item));
    }

    @Operation(summary = "Servicio que elimina un item")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @DeleteMapping(path = "/items/{itemId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ItemDeletedResponse> deleteItem(@PathVariable Long itemId, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        Long cartId = cartService.deleteItem(itemId, token);
        return ResponseEntity.ok(new ItemDeletedResponse(cartId));
    }

    @Operation(summary = "Servicio que realiza el checkout")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(mediaType =
                    MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping(path = "/{userId}/checkout", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CheckoutResponse> checkout(@PathVariable Long userId, @RequestHeader(HttpHeaders.AUTHORIZATION) String token) throws CartException {
        cartService.checkout(userId, token);
        return ResponseEntity.ok(new CheckoutResponse());
    }
}
