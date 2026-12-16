package com.sistema_corporativos.trabalhoAPI.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolverChamadoRequest(@NotBlank @Size(max = 3000) String solucao) {}
