
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.Payment;
import com.marketplace.multivendor.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Make Payment
    @PostMapping("/make")
    public ResponseEntity<?> makePayment(
            @RequestParam Long orderId,
            @RequestParam String paymentMethod,
            @RequestParam String transactionId) {

        try {
            Payment payment = paymentService.makePayment(
                    orderId, paymentMethod, transactionId);

            return ResponseEntity.ok(payment);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get All Payments
    @GetMapping
    public ResponseEntity<?> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
}
