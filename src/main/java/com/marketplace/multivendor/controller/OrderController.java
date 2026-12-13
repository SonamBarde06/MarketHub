
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.CustomerOrder;
import com.marketplace.multivendor.service.OrderService;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place Customer Order
    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(
            @RequestParam Long customerId,
            @RequestParam String shippingAddress) {

        try {
            CustomerOrder order = orderService.placeOrder(
                    customerId, shippingAddress);

            return ResponseEntity.ok(order);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get Customer Order History
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getCustomerOrders(
            @PathVariable Long customerId) {

        try {
            return ResponseEntity.ok(
                    orderService.getCustomerOrders(customerId));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get All Marketplace Orders
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            return ResponseEntity.ok(orderService.getAllOrders());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
