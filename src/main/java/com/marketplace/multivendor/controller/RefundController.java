
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.Refund;
import com.marketplace.multivendor.service.RefundService;

@RestController
@RequestMapping("/api/refunds")
@CrossOrigin(origins = "*")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestRefund(
            @RequestParam Long customerId,
            @RequestParam Long orderId,
            @RequestParam String reason) {

        try {
            Refund refund = refundService.requestRefund(
                    customerId, orderId, reason);

            return ResponseEntity.ok(refund);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllRefunds() {
        return ResponseEntity.ok(refundService.getAllRefunds());
    }
}
