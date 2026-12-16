package com.sistema_corporativos.trabalhoAPI.service;

import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.UserType;
import com.sistema_corporativos.trabalhoAPI.model.Usuario;
import com.sistema_corporativos.trabalhoAPI.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminSeedRunner implements CommandLineRunner {
  private final UsuarioRepository users;
  private final PasswordEncoder passwordEncoder;
  private final String adminEmail;
  private final String adminPassword;

  public AdminSeedRunner(
      UsuarioRepository users,
      PasswordEncoder passwordEncoder,
      @Value("${app.admin.email}") String adminEmail,
      @Value("${app.admin.password}") String adminPassword) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
    this.adminEmail = adminEmail;
    this.adminPassword = adminPassword;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (users.findByEmailIgnoreCase(adminEmail).isEmpty()) {
      Usuario admin = new Usuario();
      admin.setNome("Administrador");
      admin.setEmail(adminEmail);
      admin.setSenha(passwordEncoder.encode(adminPassword));
      admin.setMatricula("ADMIN001");
      admin.setTipo(UserType.ADMIN);
      admin.setAtivo(true);
      users.save(admin);
    }
  }
}
