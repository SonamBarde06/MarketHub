
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.VendorCommission;

public interface VendorCommissionRepository extends JpaRepository<VendorCommission, Long> {
}
