
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.Customer;
import com.marketplace.multivendor.service.CustomerService;

@RestController
@RequestMapping("/api/auth")
public class CustomerRegistrationController {

    private final CustomerService customerService;

    public CustomerRegistrationController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/register/customer")
    public ResponseEntity<?> registerCustomer(@RequestBody Customer customer) {

        try {
            Customer savedCustomer = customerService.saveCustomer(customer);

            return ResponseEntity.ok("Customer registered successfully. ID: "
                    + savedCustomer.getId());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
