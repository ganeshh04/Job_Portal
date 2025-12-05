package com.amexmart.service.impl;

import com.amexmart.model.Product;
import com.amexmart.model.Review;
import com.amexmart.repository.ProductRepository;
import com.amexmart.repository.ReviewRepository;
import com.amexmart.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    @Override
    public Review addReview(Long productId, Review review) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        review.setProduct(p);
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getReviews(Long productId) {
        return reviewRepository.findByProduct_Id(productId);
    }
}
