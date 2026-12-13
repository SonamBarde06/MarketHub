
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.VendorCommission;
import com.marketplace.multivendor.service.CommissionService;

@RestController
@RequestMapping("/api/commissions")
public class CommissionController {

    private final CommissionService commissionService;

    public CommissionController(CommissionService commissionService) {
        this.commissionService = commissionService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<?> calculateCommission(
            @RequestParam Long vendorId,
            @RequestParam Long orderId,
            @RequestParam double commissionPercentage) {

        try {
            VendorCommission commission =
                    commissionService.calculateCommission(
                            vendorId, orderId, commissionPercentage);

            return ResponseEntity.ok(commission);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllCommissions() {
        return ResponseEntity.ok(
                commissionService.getAllCommissions());
    }
}
