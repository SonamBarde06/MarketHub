
package com.marketplace.multivendor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.multivendor.entity.CartItem;
import com.marketplace.multivendor.entity.Cart;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByCart(Cart cart);

}
