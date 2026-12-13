
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

}
