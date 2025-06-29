package com.archpatterns.cart.repository;

import com.archpatterns.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    CartItem findFirstById(Long id);
}
