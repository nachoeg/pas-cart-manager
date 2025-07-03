package com.archpatterns.cart.service;


import com.archpatterns.cart.dto.CartRequest;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.Cart;
import com.archpatterns.cart.repository.CartItemRepository;
import com.archpatterns.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDate;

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


}
