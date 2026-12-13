
package com.marketplace.multivendor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.marketplace.multivendor.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

}
