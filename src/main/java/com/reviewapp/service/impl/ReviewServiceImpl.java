package com.reviewapp.service.impl;



import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reviewapp.dto.request.ReviewRequestDto;
import com.reviewapp.dto.response.ReviewResponseDto;
import com.reviewapp.entity.Product;
import com.reviewapp.entity.Review;
import com.reviewapp.entity.User;
import com.reviewapp.exception.DuplicateResourceException;
import com.reviewapp.exception.ResourceNotFoundException;
import com.reviewapp.exception.UnauthorizedException;
import com.reviewapp.repository.ProductRepository;
import com.reviewapp.repository.ReviewRepository;
import com.reviewapp.repository.UserRepository;
import com.reviewapp.service.ProductService;
import com.reviewapp.service.ReviewService;

@Service
public class ReviewServiceImpl implements ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    
    public ReviewServiceImpl(ReviewRepository reviewRepository,
                            UserRepository userRepository,
                            ProductRepository productRepository,
                            ProductService productService) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.productService = productService;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getReviewsByProductId(Long productId) {
        List<Review> reviews = reviewRepository.findByProductId(productId);
        return reviews.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ReviewResponseDto createReview(ReviewRequestDto request, String username) {
        // 1. Username ile user bul
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + username));
        
        // 2. ProductId ile product bul
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + request.getProductId()));
        
        // 3. Daha önce review yazılmış mı kontrol et
        if (reviewRepository.existsByUserAndProduct(user, product)) {
            throw new DuplicateResourceException("Bu ürüne zaten yorum yazmışsınız");
        }
        
        // 4. Review oluştur ve kaydet
        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
        
        Review savedReview = reviewRepository.save(review);
        
        // 5. Product rating'ini güncelle
        productService.updateProductRating(product.getId());
        
        // 6. DTO'ya çevir ve döndür
        return convertToDto(savedReview);
    }
    
    @Override
    @Transactional
    public ReviewResponseDto updateReview(Long reviewId, ReviewRequestDto request, String username) {
        // 1. Review'i bul
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Yorum bulunamadı: " + reviewId));
        
        // 2. Username ile user bul
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + username));
        
        // 3. Authorization kontrolü: Kullanıcı kendi review'ini mi güncelliyor?
        // User.id primitive long olduğu için == ile karşılaştırıyoruz
        if (review.getUser().getId() != user.getId()) {
            throw new UnauthorizedException("Sadece kendi yorumunuzu güncelleyebilirsiniz");
        }
        
        // 4. Review'i güncelle
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        
        Review updatedReview = reviewRepository.save(review);
        
        // 5. Product rating'ini güncelle
        productService.updateProductRating(review.getProduct().getId());
        
        // 6. DTO'ya çevir ve döndür
        return convertToDto(updatedReview);
    }
    
    @Override
    @Transactional
    public void deleteReview(Long reviewId, String username, boolean isAdmin) {
        // 1. Review'i bul
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Yorum bulunamadı: " + reviewId));
        
        // 2. Username ile user bul
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + username));
        
        // 3. Authorization kontrolü
        if (!isAdmin && review.getUser().getId() != user.getId()) {
            throw new UnauthorizedException("Sadece kendi yorumunuzu silebilirsiniz");
        }
        
        // 4. ProductId'yi sakla (silmeden önce)
        Long productId = review.getProduct().getId();
        
        // 5. Review'i sil
        reviewRepository.delete(review);
        
        // 6. Product rating'ini güncelle
        productService.updateProductRating(productId);
    }
    
    private ReviewResponseDto convertToDto(Review review) {
        return ReviewResponseDto.builder()
                .id(review.getId())
                .username(review.getUser().getUsername())
                .productId(review.getProduct().getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}