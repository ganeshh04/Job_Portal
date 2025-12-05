package com.amexmart.service;

import com.amexmart.model.Review;

import java.util.List;

public interface ReviewService {
    Review addReview(Long productId, Review review);
    List<Review> getReviews(Long productId);
}

