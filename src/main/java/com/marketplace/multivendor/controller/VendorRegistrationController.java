
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.Vendor;
import com.marketplace.multivendor.service.VendorService;

@RestController
@RequestMapping("/api/auth")
public class VendorRegistrationController {

    private final VendorService vendorService;

    public VendorRegistrationController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @PostMapping("/register/vendor")
    public ResponseEntity<?> registerVendor(@RequestBody Vendor vendor) {

        try {
            Vendor savedVendor = vendorService.registerVendor(vendor);

            return ResponseEntity.ok(
                "Vendor registered successfully. ID: " + savedVendor.getId()
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
