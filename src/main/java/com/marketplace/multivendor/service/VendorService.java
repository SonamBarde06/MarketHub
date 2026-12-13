
package com.marketplace.multivendor.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.marketplace.multivendor.entity.Vendor;
import com.marketplace.multivendor.repository.VendorRepository;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final PasswordEncoder passwordEncoder;

    public VendorService(VendorRepository vendorRepository,
                         PasswordEncoder passwordEncoder) {
        this.vendorRepository = vendorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register Vendor
    public Vendor registerVendor(Vendor vendor) {

        if (vendorRepository.existsByEmail(vendor.getEmail())) {
            throw new RuntimeException("Vendor email already registered");
        }

        vendor.setPassword(passwordEncoder.encode(vendor.getPassword()));
        vendor.setStatus("PENDING");

        return vendorRepository.save(vendor);
    }

    // Get All Vendors
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    // Get Vendor By ID
    public Vendor getVendorById(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
    }

    // Approve Vendor
    public Vendor approveVendor(Long id) {
        Vendor vendor = getVendorById(id);

        if ("REJECTED".equals(vendor.getStatus())) {
            throw new RuntimeException("Rejected vendor cannot be approved");
        }

        vendor.setStatus("APPROVED");
        return vendorRepository.save(vendor);
    }

    // Reject Vendor
    public Vendor rejectVendor(Long id) {
        Vendor vendor = getVendorById(id);

        vendor.setStatus("REJECTED");
        return vendorRepository.save(vendor);
    }
}
