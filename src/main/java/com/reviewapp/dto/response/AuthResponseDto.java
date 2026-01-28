package com.reviewapp.dto.response;

import com.reviewapp.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class AuthResponseDto {

	private String token; // JWT token
	private String tokenType; // "Bearer" (genelde sabit)
	private String username; // Kullanıcı adı
	private Role role; // USER veya ADMIN
}
