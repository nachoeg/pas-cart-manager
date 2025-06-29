package com.archpatterns.cart.service;


import com.archpatterns.cart.dto.CartItemDto;
import com.archpatterns.cart.dto.CartRequest;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.Cart;
import com.archpatterns.cart.model.CartItem;
import com.archpatterns.cart.repository.CartItemRepository;
import com.archpatterns.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static java.lang.Double.valueOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.time.LocalDate;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private CartService cartService;


    @Test
    void createCartShouldCreateAndReturnCartId() throws CartException {
        // Arrange
        String tokenWithoutBearer = "abc.def.ghi";
        String emailFromToken = "user@example.com";

        CartRequest request = new CartRequest();
        request.setUserId(101L);

        Cart savedCart = Cart.builder()
                .id(1L)
                .userId(101L)
                .email(emailFromToken)
                .creationDate(LocalDate.now())
                .build();

        Mockito.when(jwtService.extractEmail(tokenWithoutBearer)).thenReturn(emailFromToken);
        Mockito.when(cartRepository.save(Mockito.any(Cart.class))).thenReturn(savedCart);


        String token = "Bearer abc.def.ghi";

        // Act
        Long result = cartService.createCart(request, token);

        // Assert
        assertEquals(1L, result);
        Mockito.verify(jwtService).extractEmail(tokenWithoutBearer);
        Mockito.verify(cartRepository).save(Mockito.any(Cart.class));
    }

    @Test
    void testListItemsReturnsActiveItemsWhenUserIsValid() throws Exception {
        Long userId = 101L;
        String tokenEmail = "user@example.com";

        // Crear mock de carrito
        Cart cart = Cart.builder()
                .userId(userId)
                .email(tokenEmail)
                .build();

        CartItem activeItem = CartItem.builder()
                .id(1L)
                .productName("Mouse")
                .quantity(1)
                .active(true)
                .cart(cart)
                .build();

        CartItem inactiveItem = CartItem.builder()
                .id(2L)
                .productName("Teclado")
                .quantity(1)
                .active(false)
                .cart(cart)
                .build();

        cart.setCartItems(List.of(activeItem, inactiveItem));

        Mockito.when(cartRepository.findFirstByUserId(userId)).thenReturn(cart);
        Mockito.when(jwtService.extractEmail("mocked-token")).thenReturn(tokenEmail);
        Mockito.when(jwtService.extractRoles("mocked-token")).thenReturn(new String[]{"BUYER"});

        String token = "Bearer mocked-token";

        List<CartItemDto> result = cartService.listItems(userId, token);

        assertEquals(1, result.size());
        assertEquals("Mouse", result.get(0).getProductName());
    }

    @Test
    void testGetItemReturnsDtoWhenUserIsAuthorized() throws Exception {
        // Datos de prueba
        Long itemId = 1L;
        String tokenWithoutPrefix = "mocked-token";
        String userEmail = "user@example.com";

        // Crear mocks
        Cart cart = Cart.builder()
                .userId(101L)
                .email(userEmail)
                .build();

        CartItem item = CartItem.builder()
                .id(itemId)
                .productName("Mouse")
                .price(valueOf(2000))
                .quantity(2)
                .active(true)
                .cart(cart)
                .build();

        cart.setCartItems(List.of(item));

        // Simular comportamiento de dependencias
        Mockito.when(cartItemRepository.findFirstById(itemId)).thenReturn(item);
        Mockito.when(jwtService.extractEmail(tokenWithoutPrefix)).thenReturn(userEmail);
        Mockito.when(jwtService.extractRoles(tokenWithoutPrefix)).thenReturn(new String[] {});

        String token = "Bearer mocked-token";

        // Ejecutar
        CartItemDto result = cartService.getItem(itemId, token);

        // Verificar
        assertNotNull(result);
        assertEquals(itemId, result.getCartItemId());
        assertEquals("Mouse", result.getProductName());
        assertEquals(2, result.getQuantity());
        assertEquals(valueOf(2000), result.getPrice());
    }



}
