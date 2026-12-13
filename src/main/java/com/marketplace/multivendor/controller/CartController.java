
package com.marketplace.multivendor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.marketplace.multivendor.entity.CartItem;
import com.marketplace.multivendor.service.CartService;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add Product To Cart
    @PostMapping("/add")
    public CartItem addToCart(
            @RequestParam Long customerId,
            @RequestParam Long productId,
            @RequestParam int quantity) {

        return cartService.addToCart(customerId, productId, quantity);
    }

    // View Customer Cart
    @GetMapping("/{customerId}")
    public List<CartItem> getCartItems(@PathVariable Long customerId) {
        return cartService.getCartItems(customerId);
    }

    // Calculate Cart Total
    @GetMapping("/{customerId}/total")
    public double calculateCartTotal(@PathVariable Long customerId) {
        return cartService.calculateCartTotal(customerId);
    }

    // Update Cart Quantity
    @PutMapping("/update")
    public CartItem updateQuantity(
            @RequestParam Long customerId,
            @RequestParam Long itemId,
            @RequestParam int quantity) {

        return cartService.updateQuantity(customerId, itemId, quantity);
    }

    // Remove Item From Cart
    @DeleteMapping("/remove")
    public String removeFromCart(
            @RequestParam Long customerId,
            @RequestParam Long itemId) {

        cartService.removeFromCart(customerId, itemId);
        return "Product removed from cart successfully";
    }
}
