package com.reviewapp.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponseDto {
	private Long id;
	private String name;
	private String description; // Entity'de "descpription" var, mapping'de dikkat!
	private String category;
	private BigDecimal price;
	private BigDecimal averageRating; // Otomatik hesaplanan ortalama
	private Integer reviewCount; // Toplam yorum sayısı
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
