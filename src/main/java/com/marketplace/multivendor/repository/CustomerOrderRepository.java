
package com.marketplace.multivendor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.multivendor.entity.CustomerOrder;
import com.marketplace.multivendor.entity.Customer;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByCustomer(Customer customer);

}
