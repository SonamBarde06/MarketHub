
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {
}
