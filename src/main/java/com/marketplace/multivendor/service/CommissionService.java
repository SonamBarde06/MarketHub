
package com.marketplace.multivendor.service;

import org.springframework.stereotype.Service;

import com.marketplace.multivendor.entity.Vendor;
import com.marketplace.multivendor.entity.CustomerOrder;
import com.marketplace.multivendor.entity.VendorCommission;

import com.marketplace.multivendor.repository.VendorRepository;
import com.marketplace.multivendor.repository.CustomerOrderRepository;
import com.marketplace.multivendor.repository.VendorCommissionRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommissionService {

    private final VendorRepository vendorRepository;
    private final CustomerOrderRepository orderRepository;
    private final VendorCommissionRepository commissionRepository;

    public CommissionService(VendorRepository vendorRepository,
                             CustomerOrderRepository orderRepository,
                             VendorCommissionRepository commissionRepository) {
        this.vendorRepository = vendorRepository;
        this.orderRepository = orderRepository;
        this.commissionRepository = commissionRepository;
    }

    public VendorCommission calculateCommission(
            Long vendorId, Long orderId, double commissionPercentage) {

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (commissionPercentage < 0 || commissionPercentage > 100) {
            throw new RuntimeException("Invalid commission percentage");
        }

        double orderAmount = order.getTotalAmount();

        double commissionAmount =
                orderAmount * commissionPercentage / 100;

        double vendorEarning = orderAmount - commissionAmount;

        VendorCommission commission = new VendorCommission();
        commission.setVendor(vendor);
        commission.setOrder(order);
        commission.setOrderAmount(orderAmount);
        commission.setCommissionPercentage(commissionPercentage);
        commission.setCommissionAmount(commissionAmount);
        commission.setVendorEarning(vendorEarning);
        commission.setCreatedAt(LocalDateTime.now());

        return commissionRepository.save(commission);
    }

    public List<VendorCommission> getAllCommissions() {
        return commissionRepository.findAll();
    }
}
