
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
