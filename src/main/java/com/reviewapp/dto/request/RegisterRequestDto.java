package com.reviewapp.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class RegisterRequestDto {

	@NotBlank(message = "Kullanıcı adı boş olamaz")
	@Size(min = 3, max = 50, message = "Kullanıcı adı 3-50 karakter arası olmalıdır")
	private String username;

	@NotBlank(message = "E-posta boş olamaz")
	@Email(message = "Geçerli bir e-posta giriniz")
	private String email;

	@NotBlank(message = "Şifre boş olamaz")
	@Size(min = 8, message = "Şifre en az 8 karakter olmalıdır")
	private String password;

	@Size(max = 50, message = " Ad en fazla 50 karakter olabilir")
	private String firstName;

	@Size(max = 50, message = "Soyad em fazla 50 karakter olabilir")
	private String lastName;

}
