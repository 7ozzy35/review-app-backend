package com.reviewapp.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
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

public class ProductRequestDto {

	@NotBlank(message = "Ürün adı boş olamaz")
	@Size(max = 200, message = "Ürün adı en fazla 200 karater olabilir")
	private String name;

	@Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir")
	private String description;

	@Size(max = 100, message = "Kategori en fazla 100 karakter olabilir")
	private String category;

	@NotNull(message = "Fiyat boş olamaz")
	@DecimalMin(value = "0.0", inclusive = false, message = "Fiyat 0'dan büyük olmalıdır")
	private BigDecimal price;
}
