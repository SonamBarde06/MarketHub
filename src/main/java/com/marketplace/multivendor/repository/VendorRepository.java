
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.Vendor;

public interface VendorRepository extends JpaRepository<Vendor, Long> {

    boolean existsByEmail(String email);

}
