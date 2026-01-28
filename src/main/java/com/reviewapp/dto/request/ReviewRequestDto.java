package com.reviewapp.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ReviewRequestDto {

	@NotNull(message = "Ürün ID'si boş olamaz")
	private Long productId;

	@NotNull(message = "Rating boş olamaz")
	@Min(value = 1, message = "Rating en az 1 olmalıdır")
	@Max(value = 5, message = "Rating en fazla 5 olmalıdır")
	private Integer rating;

	@NotBlank(message = "Yorum boş olamaz")
	@Size(min = 10, message = "Yorum en az 10 karakter olmalıdır")
	private String comment;

}
