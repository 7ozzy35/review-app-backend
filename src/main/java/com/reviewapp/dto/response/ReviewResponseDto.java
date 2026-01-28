package com.reviewapp.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponseDto {

	private Long id;
	private String username; // Yorumu yazan kullanıcının adı (User entity'den)
	private Long productId; // Hangi ürüne yazıldığı
	private Integer rating; // 1-5 arası puan
	private String comment; // Yorum metni
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
