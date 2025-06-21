package com.archpatterns.cart.service;

import com.archpatterns.cart.client.DeliveryClient;
import com.archpatterns.cart.client.ProductClient;
import com.archpatterns.cart.client.WalletClient;
import com.archpatterns.cart.dto.*;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.Cart;
import com.archpatterns.cart.model.CartItem;
import com.archpatterns.cart.repository.CartItemRepository;
import com.archpatterns.cart.repository.CartRepository;
import com.archpatterns.cart.utils.Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static com.archpatterns.cart.utils.Util.convertToItemDto;
import static com.archpatterns.cart.utils.Util.genericError;


@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final RestTemplate restTemplate;
    private final ProductClient productClient;
    private final WalletClient walletClient;
    private final DeliveryClient deliveryClient;


    public Long createCart(CartRequest request) {
        try {
            var newCart = cartRepository.save(Cart.builder().userId(request.getUserId()).creationDate(LocalDate.now()).build());
            return newCart.getId();
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public List<CartItemDto> listItems(Long userId) throws CartException {
        try {
            Cart cart = cartRepository.findFirstByUserId(userId);
            if (cart == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el carrito del user solicitado").build());
            }
            return cart.getCartItems().stream().map(Util::convertToItemDto).collect(Collectors.toList());
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public CartItemDto getItem(Long itemId) throws CartException {
        try {
            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            return convertToItemDto(item);
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public CartItem increaseAmount(Long itemId) throws CartException {
        try {
            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            var newAmount = item.getQuantity() + 1;
            item.setQuantity(newAmount);
            cartItemRepository.save(item);
            return item;
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public CartItem decreaseAmount(Long itemId) throws CartException {
        try {

            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            var newAmount = item.getQuantity() - 1;
            if (newAmount < 1) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("Debe tener al menos 1 unidad").build());
            }
            item.setQuantity(newAmount);
            cartItemRepository.save(item);
            return item;
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public CartItem addItem(Long userId, AddItemRequest itemRequest) throws CartException {
        try {
            Cart cart = cartRepository.findFirstByUserId(userId);
            if (cart == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el carrito del user solicitado").build());
            }
            if (cart.getCartItems().stream().anyMatch(it -> it.getProductId().equals(itemRequest.getProductId()))) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No puede haber múltiples items para el mismo producto").build());
            }
            if (itemRequest.getQuantity() <= 0) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("Debe tener al menos 1 unidad").build());
            }
            if (itemRequest.getPrice() <= 0) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("Debe tener precio mayor a 0").build());
            }
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .date(LocalDate.now())
                    .quantity(itemRequest.getQuantity())
                    .productId(itemRequest.getProductId())
                    .productName(itemRequest.getProductName())
                    .price(itemRequest.getPrice())
                    .build();

            cartItemRepository.save(item);
            return item;
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public Long deleteItem(Long itemId) throws CartException {
        try {
            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }

            cartItemRepository.delete(item);

            Cart cart = item.getCart();
            cart.getCartItems().remove(item);
            cartRepository.save(cart);
            return cart.getId();
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public Long checkout(Long userId) throws CartException {
        Cart cart = cartRepository.findFirstByUserId(userId);
        if (cart == null) {
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No se encontró el carrito del user solicitado").build());
        }
        Double totalPrice = cart.calcTotalPrice();

        /*
        try {
            productClient.reserve(cart.getCartItems());
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No se pudo reservar stock").build());
        }

        // Paso 2: debitar wallet
        try {
            walletClient.withdraw(userId, totalPrice);
        } catch (Exception e) {
            // Compensación: des-reservar stock
            productClient.release(cart.getCartItems());
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No hay saldo suficiente").build());

        }

        // Paso 3: crear órdenes
        try {
            deliveryClient.createOrders(cart.getCartItems());
        } catch (Exception e) {
            // Compensaciones:
            walletClient.deposit(userId, totalPrice);
            productClient.release(cart.getCartItems());
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("Error al crear órdenes de entrega").build());
        }
        */

        return cart.getId();
    }
}
