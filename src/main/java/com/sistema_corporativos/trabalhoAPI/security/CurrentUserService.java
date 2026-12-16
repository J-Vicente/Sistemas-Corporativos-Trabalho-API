package com.sistema_corporativos.trabalhoAPI.security;

import com.sistema_corporativos.trabalhoAPI.exception.ResourceNotFoundException;
import com.sistema_corporativos.trabalhoAPI.model.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("currentUserService")
public class CurrentUserService {
  public Usuario getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.getPrincipal() instanceof Usuario user) {
      return user;
    }
    throw new ResourceNotFoundException("Usuário autenticado");
  }
}
