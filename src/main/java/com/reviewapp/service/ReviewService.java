package com.reviewapp.service;

import com.reviewapp.dto.request.ReviewRequestDto;
import com.reviewapp.dto.response.ReviewResponseDto;

import java.util.List;

public interface ReviewService {

	List<ReviewResponseDto> getReviewsByProductId(Long productId);
    ReviewResponseDto createReview(ReviewRequestDto request, String username);
    ReviewResponseDto updateReview(Long reviewId, ReviewRequestDto request, String username);
    void deleteReview(Long reviewId, String username, boolean isAdmin);
}
