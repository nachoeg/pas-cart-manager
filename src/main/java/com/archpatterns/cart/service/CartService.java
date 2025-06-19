package com.archpatterns.cart.service;

import com.archpatterns.cart.dto.CartRequest;
import com.archpatterns.cart.exceptions.CartException;
import com.archpatterns.cart.model.Cart;
import com.archpatterns.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import static com.archpatterns.cart.utils.Util.genericError;


@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;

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
}
