
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
