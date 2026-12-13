
package com.marketplace.multivendor.service;

import org.springframework.stereotype.Service;

import com.marketplace.multivendor.entity.Refund;
import com.marketplace.multivendor.entity.Customer;
import com.marketplace.multivendor.entity.CustomerOrder;

import com.marketplace.multivendor.repository.RefundRepository;
import com.marketplace.multivendor.repository.CustomerRepository;
import com.marketplace.multivendor.repository.CustomerOrderRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundService {

    private final RefundRepository refundRepository;
    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;

    public RefundService(RefundRepository refundRepository,
                         CustomerRepository customerRepository,
                         CustomerOrderRepository orderRepository) {
        this.refundRepository = refundRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public Refund requestRefund(Long customerId, Long orderId, String reason) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new RuntimeException("This order does not belong to the customer");
        }

        if (!"PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new RuntimeException("Only paid orders can be refunded");
        }

        Refund refund = new Refund();
        refund.setCustomer(customer);
        refund.setOrder(order);
        refund.setRefundAmount(order.getTotalAmount());
        refund.setReason(reason);
        refund.setRefundStatus("REQUESTED");
        refund.setRequestDate(LocalDateTime.now());

        return refundRepository.save(refund);
    }

    public List<Refund> getAllRefunds() {
        return refundRepository.findAll();
    }
}
