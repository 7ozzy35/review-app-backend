package com.reviewapp.service.impl;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ReviewServiceImpl reviewService;


    @Test
    void createReview_whenRequestIsValid_shouldCreateReviewSuccessfully() {
        // Arrange
        String username = "testuser";
        Long productId = 10L;
        
        ReviewRequestDto request = new ReviewRequestDto();
        request.setProductId(productId);
        request.setRating(5);
        request.setComment("This is a test comment");

        User user = new User();
        user.setId(100L);
        user.setUsername(username);


        Product product = new Product();
        product.setId(productId);

        Review savedReview = Review.builder()
        .id(100L)
        .user(user)
        .product(product)
        .rating(request.getRating())
        .comment(request.getComment())
        .build();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(reviewRepository.existsByUserAndProduct(user, product)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenReturn(savedReview);


        // Act
        ReviewResponseDto response = reviewService.createReview(request, username);

        // Assert
        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getUsername()).isEqualTo(username);
        assertThat(response.getProductId()).isEqualTo(productId);
        assertThat(response.getRating()).isEqualTo(5);
        assertThat(response.getComment()).isEqualTo("This is a test comment");
     
     
        // Assert - gerçekten nasıl kaydedildiğini kontrol et
        ArgumentCaptor<Review> reviewCaptor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(reviewCaptor.capture());
        Review toSave = reviewCaptor.getValue();

        assertThat(toSave.getUser()).isEqualTo(user);
        assertThat(toSave.getProduct()).isEqualTo(product);
        assertThat(toSave.getRating()).isEqualTo(5);
        assertThat(toSave.getComment()).isEqualTo("This is a test comment");

        // Product rating güncellemesinin çağrıldığını kontrol et
        verify(productService).updateProductRating(productId);
    
        
    
        }

    @Test
    void createReview_whenUserAlreadyReviewedProduct_shouldThrowDuplicateResourceException() {
            // Arrange
            String username = "testUser";
            Long productId = 10L;
    
            ReviewRequestDto request = new ReviewRequestDto();
            request.setProductId(productId);
            request.setRating(4);
            request.setComment("İkinci yorum denemesi");
    
            User user = new User();
            user.setId(100L);
            user.setUsername(username);
    
            Product product = new Product();
            product.setId(productId);
    
            when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(reviewRepository.existsByUserAndProduct(user, product)).thenReturn(true);
    
            // Act & Assert
            assertThrows(DuplicateResourceException.class,
                    () -> reviewService.createReview(request, username));
    
            verify(reviewRepository, never()).save(any());
            verify(productService, never()).updateProductRating(anyLong());
        }

    }

    
