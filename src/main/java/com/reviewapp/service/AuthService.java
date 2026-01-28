package com.reviewapp.service;

import com.reviewapp.dto.request.LoginRequestDto;
import com.reviewapp.dto.request.RegisterRequestDto;
import com.reviewapp.dto.response.AuthResponseDto;

public interface AuthService {

	AuthResponseDto register(RegisterRequestDto request);

	AuthResponseDto login(LoginRequestDto request);
}
