package com.archpatterns.cart.repository;

import com.archpatterns.cart.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Cart findFirstByUserId(Long userId);
}
