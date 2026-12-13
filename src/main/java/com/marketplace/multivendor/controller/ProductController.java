
package com.marketplace.multivendor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.marketplace.multivendor.entity.Product;
import com.marketplace.multivendor.service.ProductService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get All Products
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Get Product By ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Add Product - Vendor
    @PostMapping("/vendor/{vendorId}")
    public Product addProduct(@PathVariable Long vendorId,
                              @RequestBody Product product) {
        return productService.addProduct(vendorId, product);
    }

    // Get Products By Vendor
    @GetMapping("/vendor/{vendorId}")
    public List<Product> getVendorProducts(@PathVariable Long vendorId) {
        return productService.getVendorProducts(vendorId);
    }

    // Update Vendor Product
    @PutMapping("/vendor/{vendorId}/{productId}")
    public Product updateProduct(@PathVariable Long vendorId,
                                 @PathVariable Long productId,
                                 @RequestBody Product product) {
        return productService.updateProduct(vendorId, productId, product);
    }

    // Delete Vendor Product
    @DeleteMapping("/vendor/{vendorId}/{productId}")
    public String deleteProduct(@PathVariable Long vendorId,
                                @PathVariable Long productId) {
        productService.deleteProduct(vendorId, productId);
        return "Product deleted successfully";
    }
}
