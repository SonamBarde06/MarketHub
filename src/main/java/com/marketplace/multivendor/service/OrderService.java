
package com.marketplace.multivendor.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.marketplace.multivendor.entity.*;
import com.marketplace.multivendor.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;

    public OrderService(
            CustomerOrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            CustomerRepository customerRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
    }

    // Place Customer Order
    @Transactional
    public CustomerOrder placeOrder(Long customerId, String shippingAddress) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findByCart(cart);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double total = 0;

        for (CartItem item : cartItems) {

            Product product = item.getProduct();

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for " + product.getProductName());
            }

            total += product.getPrice() * item.getQuantity();
        }

        CustomerOrder order = new CustomerOrder();

        order.setCustomer(customer);
        order.setTotalAmount(total);
        order.setShippingAddress(shippingAddress);
        order.setOrderStatus("PLACED");
        order.setPaymentStatus("PENDING");
        order.setOrderDate(LocalDateTime.now());

        order = orderRepository.save(order);

        for (CartItem item : cartItems) {

            Product product = item.getProduct();

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setVendor(product.getVendor());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItem.setSubtotal(
                    product.getPrice() * item.getQuantity());

            orderItemRepository.save(orderItem);

            product.setStockQuantity(
                    product.getStockQuantity() - item.getQuantity());
        }

        cartItemRepository.deleteAll(cartItems);

        return order;
    }

    // Get Customer Order History
    public List<CustomerOrder> getCustomerOrders(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        return orderRepository.findByCustomer(customer);
    }

    // Get All Marketplace Orders
    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }
}
