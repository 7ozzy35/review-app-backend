package com.reviewapp.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reviewapp.dto.request.ProductRequestDto;
import com.reviewapp.dto.response.ProductResponseDto;
import com.reviewapp.entity.Product;
import com.reviewapp.entity.Review;
import com.reviewapp.exception.ResourceNotFoundException;
import com.reviewapp.repository.ProductRepository;
import com.reviewapp.repository.ReviewRepository;
import com.reviewapp.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;
	private final ReviewRepository reviewRepository;

	public ProductServiceImpl(ProductRepository productRepository, ReviewRepository reviewRepository) {
		this.productRepository = productRepository;
		this.reviewRepository = reviewRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductResponseDto> getAllProducts() {
		List<Product> products = productRepository.findAll();
		return products.stream().map(this::convertToDto).collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public ProductResponseDto getProductById(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + id));
		return convertToDto(product);
	}

	@Override
	@Transactional
	public ProductResponseDto createProduct(ProductRequestDto request) {
		Product product = Product.builder()
				.name(request.getName())
				.description(request.getDescription())
				.category(request.getCategory())
				.price(request.getPrice())
				.averageRating(BigDecimal.ZERO)
				.reviewCount(0)
				.build();

		Product savedProduct = productRepository.save(product);
		return convertToDto(savedProduct);
	}

	@Override
	@Transactional
	public ProductResponseDto updateProduct(Long id, ProductRequestDto request) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ürün Bulunamadı:" + id));
		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setCategory(request.getCategory());
		product.setPrice(request.getPrice());

		Product updatedProduct = productRepository.save(product);
		return convertToDto(updatedProduct);

	}

	@Override
	@Transactional
	public void updateProductRating(Long productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı: " + productId));
		
		// Ürünün tüm review'lerini getir
		List<Review> reviews = reviewRepository.findByProductId(productId);
		
		// Eğer review yoksa, rating'i sıfırla
		if (reviews.isEmpty()) {
			product.setAverageRating(BigDecimal.ZERO);
			product.setReviewCount(0);
		} else {
			// Ortalama rating hesapla
			double averageRating = reviews.stream()
					.mapToInt(review -> review.getRating())
					.average()
					.orElse(0.0);
			
			// BigDecimal'a çevir (2 ondalık basamak)
			BigDecimal averageRatingDecimal = BigDecimal.valueOf(averageRating)
					.setScale(2, java.math.RoundingMode.HALF_UP);
			
			// Product'ı güncelle
			product.setAverageRating(averageRatingDecimal);
			product.setReviewCount(reviews.size());
		}
		
		// Veritabanına kaydet
		productRepository.save(product);
	}

	private ProductResponseDto convertToDto(Product product) {
		return ProductResponseDto.builder()
				.id(product.getId())
				.name(product.getName())
				.description(product.getDescription())
				.category(product.getCategory())
				.price(product.getPrice())
				.averageRating(product.getAverageRating())
				.reviewCount(product.getReviewCount())
				.createdAt(product.getCreatedAt())
				.updatedAt(product.getUpdatedAt())
				.build();
	}
}
