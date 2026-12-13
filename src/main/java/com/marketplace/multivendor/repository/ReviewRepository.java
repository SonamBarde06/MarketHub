
package com.marketplace.multivendor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.multivendor.entity.Review;
import com.marketplace.multivendor.entity.Product;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProduct(Product product);

}
