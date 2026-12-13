
package com.marketplace.multivendor.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.multivendor.entity.Cart;
import com.marketplace.multivendor.entity.Customer;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomer(Customer customer);

}
