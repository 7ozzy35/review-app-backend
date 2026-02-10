package com.reviewapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reviewapp.dto.request.ProductRequestDto;
import com.reviewapp.dto.response.ProductResponseDto;
import com.reviewapp.dto.response.ReviewResponseDto;
import com.reviewapp.service.ProductService;
import com.reviewapp.service.ReviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Product", description = "Ürün yönetimi API'leri")
public class ProductController {

	private final ProductService productService;
	private final ReviewService reviewService;

	public ProductController(ProductService productService, ReviewService reviewService) {
		this.productService = productService;
		this.reviewService = reviewService;
	}

	@GetMapping
	@Operation(summary = "Tüm ürünleri listeler", description = "Sistemdeki tüm ürünleri döndürür")
	@ApiResponse(responseCode = "200", description = "Başarılı")
	public ResponseEntity<List<ProductResponseDto>> getAllProducts() {

		List<ProductResponseDto> products = productService.getAllProducts();
		return ResponseEntity.ok(products);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Belirli bir ürünün detay bilgilerini döndürür")
    @ApiResponse(responseCode = "200", description = "Ürün bulundu")
    @ApiResponse(responseCode = "404", description = "Ürün bulunamadı")
	public ResponseEntity<ProductResponseDto> getProductById(@PathVariable Long id) {
		ProductResponseDto product = productService.getProductById(id);
		return ResponseEntity.ok(product);
	}

	@GetMapping("/{id}/reviews")
	public ResponseEntity<List<ReviewResponseDto>> getReviewsByProductId(@PathVariable Long id) {
		List<ReviewResponseDto> reviews = reviewService.getReviewsByProductId(id);
		return ResponseEntity.ok(reviews);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductRequestDto request) {
		ProductResponseDto product = productService.createProduct(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(product);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable Long id,
			@Valid @RequestBody ProductRequestDto request) {
		ProductResponseDto product = productService.updateProduct(id, request);
		return ResponseEntity.ok(product);
	}

}
