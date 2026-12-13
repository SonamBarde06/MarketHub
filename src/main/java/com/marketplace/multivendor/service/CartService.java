
package com.marketplace.multivendor.service;

import org.springframework.stereotype.Service;

import com.marketplace.multivendor.entity.Cart;
import com.marketplace.multivendor.entity.CartItem;
import com.marketplace.multivendor.entity.Customer;
import com.marketplace.multivendor.entity.Product;

import com.marketplace.multivendor.repository.CartRepository;
import com.marketplace.multivendor.repository.CartItemRepository;
import com.marketplace.multivendor.repository.CustomerRepository;
import com.marketplace.multivendor.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       CustomerRepository customerRepository,
                       ProductRepository productRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    // Add Product To Cart
    public CartItem addToCart(Long customerId, Long productId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!"ACTIVE".equals(product.getStatus())) {
            throw new RuntimeException("Product is not available");
        }

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setCustomer(customer);
                    newCart.setCreatedAt(LocalDateTime.now());
                    return cartRepository.save(newCart);
                });

        List<CartItem> items = cartItemRepository.findByCart(cart);

        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {

                int newQuantity = item.getQuantity() + quantity;

                if (newQuantity > product.getStockQuantity()) {
                    throw new RuntimeException("Insufficient product stock");
                }

                item.setQuantity(newQuantity);
                return cartItemRepository.save(item);
            }
        }

        if (quantity > product.getStockQuantity()) {
            throw new RuntimeException("Insufficient product stock");
        }

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);

        return cartItemRepository.save(item);
    }

    // View Cart Items
    public List<CartItem> getCartItems(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        return cartItemRepository.findByCart(cart);
    }

    // Update Cart Quantity
    public CartItem updateQuantity(Long customerId, Long itemId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to this customer");
        }

        if (quantity > item.getProduct().getStockQuantity()) {
            throw new RuntimeException("Insufficient product stock");
        }

        item.setQuantity(quantity);

        return cartItemRepository.save(item);
    }

    // Remove Item From Cart
    public void removeFromCart(Long customerId, Long itemId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to this customer");
        }

        cartItemRepository.delete(item);
    }

    // Calculate Cart Total
    public double calculateCartTotal(Long customerId) {

        List<CartItem> items = getCartItems(customerId);

        double total = 0;

        for (CartItem item : items) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }

        return total;
    }
}
