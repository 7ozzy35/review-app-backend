package com.reviewapp.service.impl;



import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reviewapp.dto.request.LoginRequestDto;
import com.reviewapp.dto.request.RegisterRequestDto;
import com.reviewapp.dto.response.AuthResponseDto;
import com.reviewapp.entity.User;
import com.reviewapp.enums.Role;
import com.reviewapp.exception.DuplicateResourceException;
import com.reviewapp.exception.ResourceNotFoundException;
import com.reviewapp.repository.UserRepository;
import com.reviewapp.security.JwtTokenProvider;
import com.reviewapp.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;

	public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenProvider = jwtTokenProvider;
	}

	@Override
	@Transactional
	public AuthResponseDto register(RegisterRequestDto request) {
		// 1. Username Kontrolü
		if (userRepository.existsByUsername(request.getUsername())) {
			throw new DuplicateResourceException("Kullanıcı adı zaten mevcut: " + request.getUsername());
		}
		// 2. Email Kontrolü
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateResourceException("E-posta zaten kayıtlı: " + request.getEmail());
		}
		// 3. Password hash'leme
		String hashedPassword = passwordEncoder.encode(request.getPassword());
		// 4. User entity oluştur
		User user = User.builder()
				.username(request.getUsername())
				.email(request.getEmail())
				.password(hashedPassword)
				.firstName(request.getFirstName())
				.lastName(request.getLastName())
				.role(Role.USER)
				.build();
		// 5. Veritabanına kaydet
		User savedUser = userRepository.save(user);
		
		// 6. JWT token oluştur
		String token = jwtTokenProvider.generateToken(savedUser.getUsername(), savedUser.getRole());

		return AuthResponseDto.builder()
				.token(token)
				.tokenType("Bearer")
				.username(savedUser.getUsername())
				.role(savedUser.getRole())
				.build();

	}

	@Override
	@Transactional(readOnly = true)
	public AuthResponseDto login(LoginRequestDto request) {
		User user = userRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + request.getUsername()));

		// 2. Password kontrolü
		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new ResourceNotFoundException("Kullanıcı adı veya şifre hatalı");
		}
		
		// 3. JWT token oluştur
		String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole());
		
		return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .role(user.getRole())
                .build();
	}
}
