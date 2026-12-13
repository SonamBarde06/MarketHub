
package com.marketplace.multivendor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.marketplace.multivendor.entity.Vendor;
import com.marketplace.multivendor.service.VendorService;

@RestController
@RequestMapping("/api/vendors")
@CrossOrigin(origins = "*")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    // Get All Vendors
    @GetMapping
    public List<Vendor> getAllVendors() {
        return vendorService.getAllVendors();
    }

    // Get Vendor By ID
    @GetMapping("/{id}")
    public Vendor getVendorById(@PathVariable Long id) {
        return vendorService.getVendorById(id);
    }

    // Approve Vendor
    @PutMapping("/{id}/approve")
    public Vendor approveVendor(@PathVariable Long id) {
        return vendorService.approveVendor(id);
    }

    // Reject Vendor
    @PutMapping("/{id}/reject")
    public Vendor rejectVendor(@PathVariable Long id) {
        return vendorService.rejectVendor(id);
    }
}
