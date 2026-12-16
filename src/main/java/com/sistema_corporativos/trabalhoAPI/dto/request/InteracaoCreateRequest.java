package com.sistema_corporativos.trabalhoAPI.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InteracaoCreateRequest(@NotBlank @Size(max = 2000) String texto) {}
