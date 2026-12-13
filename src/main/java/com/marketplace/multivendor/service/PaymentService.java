
package com.marketplace.multivendor.service;

import org.springframework.stereotype.Service;

import com.marketplace.multivendor.entity.Payment;
import com.marketplace.multivendor.entity.CustomerOrder;

import com.marketplace.multivendor.repository.PaymentRepository;
import com.marketplace.multivendor.repository.CustomerOrderRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerOrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          CustomerOrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public Payment makePayment(Long orderId, String paymentMethod,
                               String transactionId) {

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new RuntimeException("Order is already paid");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setTransactionId(transactionId);
        payment.setPaymentStatus("SUCCESS");
        payment.setPaymentDate(LocalDateTime.now());

        order.setPaymentStatus("PAID");
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
}
