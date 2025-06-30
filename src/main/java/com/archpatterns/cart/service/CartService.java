package com.archpatterns.cart.service;


import com.archpatterns.cart.client.Publisher;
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
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.util.Arrays;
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
    private final Publisher publisher;
    private final JwtService jwtService;

    public Long createCart(CartRequest request, String token) throws CartException {
        try {
            Cart cart = cartRepository.findFirstByUserId(request.getUserId());
            if (cart != null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("Este usuario ya tiene un carrito").build());
            }
            var tokenEmail = jwtService.extractEmail(token.substring(7));
            var newCart = cartRepository.save(Cart.builder().userId(request.getUserId()).email(tokenEmail).creationDate(LocalDate.now()).build());
            return newCart.getId();
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public List<CartItemDto> listItems(Long userId, String token) throws CartException {
        try {
            Cart cart = cartRepository.findFirstByUserId(userId);
            if (cart == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el carrito del user solicitado").build());
            }
            if (!isValidOwner(token.substring(7), cart.getEmail())) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No tiene permisos para acceder a este carrito").build());
            }
            return cart.getCartItems().stream().filter(item -> item.getActive() == true).map(Util::convertToItemDto).collect(Collectors.toList());
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public CartItemDto getItem(Long itemId, String token) throws CartException {
        try {
            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            if (!isValidOwner(token.substring(7), item.getCart().getEmail())) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No tiene permisos para acceder a este carrito").build());
            }
            return convertToItemDto(item);
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public CartItem increaseAmount(Long itemId, String token) throws CartException {
        try {
            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            if (!isValidOwner(token.substring(7), item.getCart().getEmail())) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No tiene permisos para acceder a este carrito").build());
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

    public CartItem decreaseAmount(Long itemId, String token) throws CartException {
        try {

            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            if (!isValidOwner(token.substring(7), item.getCart().getEmail())) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No tiene permisos para acceder a este carrito").build());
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

    public CartItem addItem(Long userId, AddItemRequest itemRequest, String token) throws CartException {
        try {
            Cart cart = cartRepository.findFirstByUserId(userId);
            if (cart == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el carrito del user solicitado").build());
            }
            if (!isValidOwner(token.substring(7), cart.getEmail())) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No tiene permisos para acceder a este carrito").build());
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
                    .active(true)
                    .build();

            cartItemRepository.save(item);
            return item;
        } catch (CartException ex) {
            throw ex;
        } catch (Exception ex) {
            throw genericError(ex);
        }
    }

    public Long deleteItem(Long itemId, String token) throws CartException {
        try {
            CartItem item = cartItemRepository.findFirstById(itemId);
            if (item == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el item solicitado").build());
            }
            if (!isValidOwner(token.substring(7), item.getCart().getEmail())) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No tiene permisos para acceder a este carrito").build());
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

    public void checkout(Long userId, String token) throws CartException {
        Cart cart = cartRepository.findFirstByUserId(userId);
        if (cart == null) {
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No se encontró el carrito del user solicitado").build());
        }
        if (!isValidOwner(token.substring(7), cart.getEmail())) {
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No tiene permisos para acceder a este carrito").build());
        }
        if (cart.getCartItems().isEmpty()) {
            throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                    .message("No se puede realizar el checkout. El carrito esta vacío").build());
        }
        List<DataQueue> listChoreoItems = cart.getCartItems().stream().filter(item -> item.getActive() == true).map(item -> DataQueue.builder()
                .cartItemId(item.getId())
                .prodId(item.getProductId())
                .prodName(item.getProductName())
                .quantity(item.getQuantity())
                .priceTotal(null)
                .buyerId(cart.getUserId())
                .sellerId(null)
                .walletId(null)
                .build())
                .toList();

        Listdata listdata = new Listdata();
        listdata.setListData(listChoreoItems);

        publisher.sendMessage(listdata);

        cart.getCartItems().forEach(item -> item.setActive(false));
        cartRepository.save(cart);
    }

    @Transactional
    public void confirmCheckout(Listdata listdata) throws CartException {
        try {
            Long userId = listdata.getListData().get(0).getBuyerId();

            Cart cart = cartRepository.findFirstByUserId(userId);

            if (cart == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el carrito del user solicitado").build());
            }

            List<Long> itemsIdsToRemove = listdata.getListData().stream().map(DataQueue::getCartItemId).toList();

            cart.getCartItems().removeIf(item -> itemsIdsToRemove.contains(item.getId()));

            cartRepository.save(cart);

            log.info("CONFIRMED CHECKOUT FOR THE ITEMS:{}", listdata);
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder()
                    .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error al eliminar items del carrito").build());
        }
    }

    @Transactional
    public void rejectCheckout(Listdata listdata) throws CartException {
        try {

            Long userId = listdata.getListData().get(0).getBuyerId();

            Cart cart = cartRepository.findFirstByUserId(userId);

            if (cart == null) {
                throw new CartException(ErrorDto.builder().code(HttpStatus.BAD_REQUEST.value())
                        .message("No se encontró el carrito del user solicitado").build());
            }

            List<Long> itemsIdsToReactivate = listdata.getListData().stream().map(DataQueue::getCartItemId).toList();

            cart.getCartItems().forEach(item -> {
                if (itemsIdsToReactivate.contains(item.getId())) {
                    item.setActive(true);
                }
            });

            cartRepository.save(cart);
            log.info("ROLLED BACK ITEMS: {}", listdata);
        } catch (Exception e) {
            throw new CartException(ErrorDto.builder()
                    .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error al activar items del carrito").build());
        }
    }

    private boolean isValidOwner(String token, String ownerEmail) throws CartException {
        String[] roles = jwtService.extractRoles(token);
        List<String> r = Arrays.stream(roles).toList();

        String tokenEmail = jwtService.extractEmail(token);
        log.info("ROLES {}", r);
        if (r.contains("ADMIN")) {
            return true;
        } else {
            return ownerEmail.equals(tokenEmail);
        }
    }
}
