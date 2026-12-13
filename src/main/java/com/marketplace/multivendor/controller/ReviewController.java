
package com.marketplace.multivendor.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.marketplace.multivendor.entity.Review;
import com.marketplace.multivendor.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/add")
    public ResponseEntity<?> addReview(
            @RequestParam Long customerId,
            @RequestParam Long productId,
            @RequestParam int rating,
            @RequestParam String comment) {

        try {
            Review review = reviewService.addReview(
                    customerId, productId, rating, comment);

            return ResponseEntity.ok(review);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getProductReviews(
            @PathVariable Long productId) {

        try {
            return ResponseEntity.ok(
                    reviewService.getProductReviews(productId));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
