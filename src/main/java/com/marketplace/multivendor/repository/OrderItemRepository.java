
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
