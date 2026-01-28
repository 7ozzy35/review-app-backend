package com.reviewapp.service;

import java.util.List;

import com.reviewapp.dto.request.ProductRequestDto;
import com.reviewapp.dto.response.ProductResponseDto;

public interface ProductService {

	List<ProductResponseDto> getAllProducts();

	ProductResponseDto getProductById(Long id);

	ProductResponseDto createProduct(ProductRequestDto request);

	ProductResponseDto updateProduct(Long id, ProductRequestDto request);

	void updateProductRating(Long productId);
}