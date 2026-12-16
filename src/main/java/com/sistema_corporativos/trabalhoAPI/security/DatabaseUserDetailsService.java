package com.sistema_corporativos.trabalhoAPI.security;

import com.sistema_corporativos.trabalhoAPI.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
  private final UsuarioRepository users;

  public DatabaseUserDetailsService(UsuarioRepository users) {
    this.users = users;
  }

  @Override
  public UserDetails loadUserByUsername(String email) {
    return users
        .findByEmailIgnoreCase(email)
        .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
  }
}
