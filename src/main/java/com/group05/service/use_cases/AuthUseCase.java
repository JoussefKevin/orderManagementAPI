package com.group05.service.use_cases;


import org.springframework.security.core.Authentication;

import com.group05.dto.AuthRequestDTO;
import com.group05.dto.AuthResponseDTO;
import com.group05.dto.RefreshTokenRequestDTO;

public interface AuthUseCase {
    AuthResponseDTO login(AuthRequestDTO request);
    AuthResponseDTO refresh(RefreshTokenRequestDTO request);
    Authentication authenticate(String username, String password);
}


