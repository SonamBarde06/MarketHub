
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.VendorLedger;

public interface VendorLedgerRepository extends JpaRepository<VendorLedger, Long> {
}
