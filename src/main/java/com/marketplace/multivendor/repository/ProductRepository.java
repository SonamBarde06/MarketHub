
package com.marketplace.multivendor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.marketplace.multivendor.entity.Product;
import com.marketplace.multivendor.entity.Vendor;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find all products belonging to a particular vendor
    List<Product> findByVendor(Vendor vendor);

}
