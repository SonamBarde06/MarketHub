
package com.marketplace.multivendor.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.marketplace.multivendor.entity.Product;
import com.marketplace.multivendor.entity.Vendor;
import com.marketplace.multivendor.repository.ProductRepository;
import com.marketplace.multivendor.repository.VendorRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final VendorRepository vendorRepository;

    public ProductService(ProductRepository productRepository,
                          VendorRepository vendorRepository) {
        this.productRepository = productRepository;
        this.vendorRepository = vendorRepository;
    }

    // Add Product - Approved Vendor Only
    public Product addProduct(Long vendorId, Product product) {

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        if (!"APPROVED".equals(vendor.getStatus())) {
            throw new RuntimeException("Vendor is not approved");
        }

        product.setVendor(vendor);
        product.setStatus("ACTIVE");

        return productRepository.save(product);
    }

    // Get All Products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get Product By ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Get Products By Vendor
    public List<Product> getVendorProducts(Long vendorId) {

        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        return productRepository.findByVendor(vendor);
    }

    // Update Vendor Product
    public Product updateProduct(Long vendorId, Long productId,
                                 Product updatedProduct) {

        Product product = getProductById(productId);

        if (!product.getVendor().getId().equals(vendorId)) {
            throw new RuntimeException("You cannot update another vendor's product");
        }

        product.setProductName(updatedProduct.getProductName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setStockQuantity(updatedProduct.getStockQuantity());
        product.setImageUrl(updatedProduct.getImageUrl());

        return productRepository.save(product);
    }

    // Delete Vendor Product
    public void deleteProduct(Long vendorId, Long productId) {

        Product product = getProductById(productId);

        if (!product.getVendor().getId().equals(vendorId)) {
            throw new RuntimeException("You cannot delete another vendor's product");
        }

        productRepository.delete(product);
    }
}
