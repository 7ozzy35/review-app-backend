package com.reviewapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class LoginRequestDto {

	@NotBlank(message = "Kullanıcı adı boş olamaz")
	private String username;

	@NotBlank(message = "Şifre boş olamaz")
	private String password;

}
