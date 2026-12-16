package com.sistema_corporativos.trabalhoAPI.dto.response;

import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.UserType;

public record TokenResponse(String accessToken, String tokenType, long expiresIn, UserType tipo) {}
