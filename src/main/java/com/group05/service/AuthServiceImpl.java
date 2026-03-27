package com.group05.service;

import com.group05.model.RefreshToken;
import com.group05.model.User;
import com.group05.repository.RefreshTokenRepository;
import com.group05.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.group05.dto.AuthRequestDTO;
import com.group05.dto.AuthResponseDTO;
import com.group05.dto.RefreshTokenRequestDTO;
import com.group05.service.use_cases.AuthUseCase;
import com.group05.util.JwtUtils;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthUseCase {

    private PasswordEncoder        passwordEncoder;
    private JwtUtils               jwtUtils;
    private UserDetailsService     userDetailsUseCase;
    private UserRepository         userRepository;
    private RefreshTokenRepository refreshTokenRepository;

    public AuthServiceImpl(
            PasswordEncoder passwordEncoder,
            JwtUtils jwtUtils,
            UserDetailsService userDetailsUseCase,
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.passwordEncoder        = passwordEncoder;
        this.jwtUtils               = jwtUtils;
        this.userDetailsUseCase     = userDetailsUseCase;
        this.userRepository         = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // ── Login ─────────────────────────────────────
    @Override
    @Transactional
    public AuthResponseDTO login(AuthRequestDTO request) {
        String username = request.getEmail();
        String password = request.getPassword();

        Authentication authentication = this.authenticate(username, password);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenRepository.revokeAllByEmail(username);

        String accessToken  = jwtUtils.createToken(authentication, user.getId());
        String refreshToken = generateAndSaveRefreshToken(username); // ← método extraído

        return new AuthResponseDTO(
                username, "User logged successfully",
                accessToken, refreshToken, true
        );
    }

    // ── Refresh ───────────────────────────────────
    @Override
    @Transactional
    public AuthResponseDTO refresh(RefreshTokenRequestDTO request) {

        RefreshToken storedToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BadCredentialsException("Refresh token no encontrado"));

        if (storedToken.isRevoked()) {
            throw new BadCredentialsException("Refresh token ya fue revocado");
        }

        if (storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadCredentialsException("Refresh token expirado");
        }

        DecodedJWT decodedJWT = jwtUtils.validateToken(request.getRefreshToken());

        if (!jwtUtils.isRefreshToken(decodedJWT)) {
            throw new BadCredentialsException("El token no es un refresh token válido");
        }

        String username = jwtUtils.extractUsername(decodedJWT);

        // ── Revocar el token usado (rotación) ─────────
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        // ── Generar nuevo access token con authorities ─
        UserDetails userDetails = userDetailsUseCase.loadUserByUsername(username);
        String authorities = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.joining(","));

        Authentication auth = new UsernamePasswordAuthenticationToken(
                username, null,
                AuthorityUtils.commaSeparatedStringToAuthorityList(authorities)
        );

        String newAccessToken  = jwtUtils.createToken(auth);
        String newRefreshToken = generateAndSaveRefreshToken(username); // ← método extraído

        return new AuthResponseDTO(
                username, "Token renovado correctamente",
                newAccessToken, newRefreshToken, true
        );
    }

    // ── Método privado reutilizable ───────────────
    private String generateAndSaveRefreshToken(String email) {
        String token = jwtUtils.createRefreshToken(email);

        RefreshToken rt = new RefreshToken();
        rt.setToken(token);
        rt.setEmail(email);
        rt.setExpiresAt(LocalDateTime.now().plusDays(7));
        rt.setRevoked(false);
        refreshTokenRepository.save(rt);

        return token;
    }

    // ── Authenticate — sin cambios ────────────────
    @Override
    public Authentication authenticate(String email, String password) {
        UserDetails userDetails = userDetailsUseCase.loadUserByUsername(email);

        if (userDetails == null) {
            throw new BadCredentialsException("Invalid email or password!");
        }

        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid email or password!");
        }

        return new UsernamePasswordAuthenticationToken(
                email,
                userDetails.getPassword(),
                userDetails.getAuthorities()
        );
    }
}