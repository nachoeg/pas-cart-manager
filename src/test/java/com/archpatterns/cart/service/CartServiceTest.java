package com.archpatterns.cart.service;


import com.archpatterns.cart.client.Publisher;
import com.archpatterns.cart.dto.*;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.Cart;
import com.archpatterns.cart.model.CartItem;
import com.archpatterns.cart.repository.CartItemRepository;
import com.archpatterns.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private JwtService jwtService;

    @Spy
    @InjectMocks
    private CartService cartService;

    @Mock
    private Publisher publisher;


    @Test
    void createCartShouldCreateAndReturnCartId() throws CartException {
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

        Long result = cartService.createCart(request, token);

        assertEquals(1L, result);
        Mockito.verify(jwtService).extractEmail(tokenWithoutBearer);
        Mockito.verify(cartRepository).save(Mockito.any(Cart.class));
    }

    @Test
    void testListItemsOk() throws Exception {
        Long userId = 1L;

        Cart cart = new Cart();
        cart.setUserId(userId);

        CartItem item1 = new CartItem(1L, LocalDate.now(), 1, 1L, "item1", 1500.0, true, cart);
        CartItem item2 = new CartItem(2L, LocalDate.now(), 1, 1L, "item2", 1500.0, false, cart);

        cart.setCartItems(List.of(item1, item2));

        String token = "Bearer valid-token";

        Mockito.when(cartRepository.findFirstByUserId(userId)).thenReturn(cart);
        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);

        List<CartItemDto> result = cartService.listItems(userId, token);

        assertEquals(1, result.size());
        assertEquals("item1", result.get(0).getProductName());
    }

    @Test
    void testGetItemOk() throws Exception {
        Long itemId = 1L;
        Long userId = 42L;

        Cart cart = new Cart();
        cart.setUserId(userId);

        CartItem item = new CartItem(
                itemId,
                LocalDate.now(),
                2,
                10L,
                "Producto de prueba",
                999.99,
                true,
                cart
        );

        String token = "Bearer valid-token";

        Mockito.when(cartItemRepository.findFirstById(itemId)).thenReturn(item);
        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);

        CartItemDto result = cartService.getItem(itemId, token);

        assertNotNull(result);
        assertEquals("Producto de prueba", result.getProductName());
        assertEquals(999.99, result.getPrice());
        assertEquals(2, result.getQuantity());
    }


    @Test
    void testIncreaseAmountOk() throws Exception {
        Long itemId = 1L;
        Long userId = 42L;

        Cart cart = new Cart();
        cart.setUserId(userId);

        CartItem item = new CartItem(
                itemId,
                LocalDate.now(),
                2,
                10L,
                "Producto de prueba",
                999.99,
                true,
                cart
        );

        String token = "Bearer valid-token";

        Mockito.when(cartItemRepository.findFirstById(itemId)).thenReturn(item);
        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);

        Mockito.when(cartItemRepository.save(Mockito.any(CartItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = cartService.increaseAmount(itemId, token);

        assertNotNull(result);
        assertEquals(3, result.getQuantity());
        assertEquals("Producto de prueba", result.getProductName());
    }


    @Test
    void testDecreaseAmountOk() throws Exception {
        Long itemId = 1L;
        Long userId = 42L;

        Cart cart = new Cart();
        cart.setUserId(userId);

        CartItem item = new CartItem(
                itemId,
                LocalDate.now(),
                2,
                10L,
                "Producto de prueba",
                999.99,
                true,
                cart
        );

        String token = "Bearer valid-token";

        Mockito.when(cartItemRepository.findFirstById(itemId)).thenReturn(item);
        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);

        Mockito.when(cartItemRepository.save(Mockito.any(CartItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = cartService.decreaseAmount(itemId, token);

        assertNotNull(result);
        assertEquals(1, result.getQuantity());
        assertEquals("Producto de prueba", result.getProductName());
    }


    @Test
    void testAddItemOk() throws Exception {
        Long userId = 42L;

        // Preparar el carrito existente
        Cart cart = new Cart();
        cart.setUserId(userId);

        // Preparar el request del item a agregar
        AddItemRequest request = AddItemRequest.builder()
                .productId(100L)
                .productName("Producto nuevo")
                .quantity(2)
                .price(1500.0)
                .build();

        String token = "Bearer valid-token";

        // Mock del repositorio y autorización
        Mockito.when(cartRepository.findFirstByUserId(userId)).thenReturn(cart);
        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);
        Mockito.when(cartItemRepository.save(Mockito.any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = cartService.addItem(userId, request, token);

        assertNotNull(result);
        assertEquals("Producto nuevo", result.getProductName());
        assertEquals(1500.0, result.getPrice());
        assertEquals(2, result.getQuantity());
        assertEquals(cart, result.getCart());
        assertTrue(result.getActive());
    }

    @Test
    void testDeleteItemOk() throws Exception {
        Long itemId = 1L;
        Long userId = 42L;
        Long cartId = 100L;

        // Crear el carrito
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setUserId(userId);

        // Crear el item a eliminar
        CartItem item = new CartItem(
                itemId,
                LocalDate.now(),
                1,
                10L,
                "Producto a eliminar",
                1500.0,
                true,
                cart
        );

        // Agregar el item al carrito
        cart.setCartItems(new ArrayList<>(List.of(item)));

        String token = "Bearer valid-token";

        // Mocks
        Mockito.when(cartItemRepository.findFirstById(itemId)).thenReturn(item);
        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);

        // save y delete no devuelven nada
        Mockito.doNothing().when(cartItemRepository).delete(item);
        Mockito.when(cartRepository.save(Mockito.any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Long result = cartService.deleteItem(itemId, token);

        assertEquals(cartId, result);
        assertTrue(cart.getCartItems().isEmpty()); // Verificamos que se eliminó del carrito
    }

    @Test
    void testCheckoutOk() throws Exception {
        Long userId = 42L;

        // Crear carrito y items activos
        Cart cart = new Cart();
        cart.setUserId(userId);

        CartItem item1 = new CartItem(1L, LocalDate.now(), 2, 10L, "Producto A", 1000.0, true, cart);
        CartItem item2 = new CartItem(2L, LocalDate.now(), 1, 20L, "Producto B", 2000.0, true, cart);

        List<CartItem> cartItems = new ArrayList<>(List.of(item1, item2));
        cart.setCartItems(cartItems);


        // Mocks
        Mockito.when(cartRepository.findFirstByUserId(userId)).thenReturn(cart);

        Mockito.doReturn(true).when(cartService).isValidOwner("valid-token", userId);
        Mockito.doNothing().when(publisher).sendMessage(Mockito.any(Listdata.class));
        Mockito.when(cartRepository.save(Mockito.any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String token = "Bearer valid-token";

        cartService.checkout(userId, token);

        // Verificamos que sendMessage fue llamado con una Listdata con los items
        ArgumentCaptor<Listdata> captor = ArgumentCaptor.forClass(Listdata.class);
        Mockito.verify(publisher).sendMessage(captor.capture());

        Listdata sent = captor.getValue();
        assertNotNull(sent);
        assertEquals(2, sent.getListData().size());

        // Verificamos que los items fueron desactivados
        assertFalse(item1.getActive());
        assertFalse(item2.getActive());
    }


    @Test
    void testConfirmCheckoutOk() throws Exception {
        Long userId = 42L;

        // Ítems en el carrito
        CartItem item1 = new CartItem(1L, LocalDate.now(), 2, 10L, "Producto A", 1000.0, true, null);
        CartItem item2 = new CartItem(2L, LocalDate.now(), 1, 20L, "Producto B", 2000.0, true, null);
        CartItem item3 = new CartItem(3L, LocalDate.now(), 1, 30L, "Producto C", 3000.0, true, null);

        // Carrito con los ítems
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setCartItems(new ArrayList<>(List.of(item1, item2, item3)));

        // Asignar el cart a los ítems
        item1.setCart(cart);
        item2.setCart(cart);
        item3.setCart(cart);

        // Crear DataQueue (solo se confirman item1 y item3)
        DataQueue dq1 = DataQueue.builder().cartItemId(1L).buyerId(userId).build();
        DataQueue dq2 = DataQueue.builder().cartItemId(3L).buyerId(userId).build();

        Listdata listdata = new Listdata();
        listdata.setListData(List.of(dq1, dq2));

        // Mock: encontrar el carrito
        Mockito.when(cartRepository.findFirstByUserId(userId)).thenReturn(cart);
        Mockito.when(cartRepository.save(Mockito.any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Ejecutar
        cartService.confirmCheckout(listdata);

        // Verificar que solo queda el item2 en el carrito
        List<CartItem> remainingItems = cart.getCartItems();
        assertEquals(1, remainingItems.size());
        assertEquals(2L, remainingItems.get(0).getId());
    }


    @Test
    void testRejectCheckoutOk() throws Exception {
        Long userId = 42L;

        // Ítems en el carrito
        CartItem item1 = new CartItem(1L, LocalDate.now(), 2, 10L, "Producto A", 1000.0, false, null);
        CartItem item2 = new CartItem(2L, LocalDate.now(), 1, 20L, "Producto B", 2000.0, false, null);
        CartItem item3 = new CartItem(3L, LocalDate.now(), 1, 30L, "Producto C", 3000.0, true, null); // ya activo

        // Carrito con los ítems
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setCartItems(new ArrayList<>(List.of(item1, item2, item3)));

        // Asignar el cart a los ítems
        item1.setCart(cart);
        item2.setCart(cart);
        item3.setCart(cart);

        // Crear DataQueue para reactivar item1 y item2
        DataQueue dq1 = DataQueue.builder().cartItemId(1L).buyerId(userId).build();
        DataQueue dq2 = DataQueue.builder().cartItemId(2L).buyerId(userId).build();

        Listdata listdata = new Listdata();
        listdata.setListData(List.of(dq1, dq2));

        // Mocks
        Mockito.when(cartRepository.findFirstByUserId(userId)).thenReturn(cart);
        Mockito.when(cartRepository.save(Mockito.any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Ejecutar
        cartService.rejectCheckout(listdata);

        // Verificar que los items indicados están activos
        assertTrue(item1.getActive());
        assertTrue(item2.getActive());
        assertTrue(item3.getActive()); // ya lo estaba
    }


}
