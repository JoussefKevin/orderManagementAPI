package com.group05.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta al autenticarse correctamente")
public class AuthResponseDTO {

    @Schema(description = "Email del usuario autenticado")
    private String username;

    @Schema(description = "Mensaje descriptivo del resultado del login")
    private String message;

    @Schema(description = "Access Token JWT")
    private String jwt;

    @Schema(description = "Refresh Token JWT")
    private String refreshToken;

    @Schema(description = "Estado del proceso de autenticación")
    private Boolean status;
}