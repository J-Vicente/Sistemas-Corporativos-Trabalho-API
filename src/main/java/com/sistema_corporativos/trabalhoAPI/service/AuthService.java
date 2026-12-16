package com.sistema_corporativos.trabalhoAPI.service;

import com.sistema_corporativos.trabalhoAPI.dto.request.LoginRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.RegisterRequest;
import com.sistema_corporativos.trabalhoAPI.dto.response.TokenResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.UsuarioResponse;
import com.sistema_corporativos.trabalhoAPI.exception.BusinessRuleException;
import com.sistema_corporativos.trabalhoAPI.mapper.UsuarioMapper;
import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.UserType;
import com.sistema_corporativos.trabalhoAPI.model.Usuario;
import com.sistema_corporativos.trabalhoAPI.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
  private final UsuarioRepository users;
  private final UsuarioMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtTokenService tokenService;

  public AuthService(
      UsuarioRepository users,
      UsuarioMapper userMapper,
      PasswordEncoder passwordEncoder,
      AuthenticationManager authenticationManager,
      JwtTokenService tokenService) {
    this.users = users;
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.tokenService = tokenService;
  }

  public UsuarioResponse register(RegisterRequest request) {
    if (users.hasUserWithEmail(request.email())) {
      throw new BusinessRuleException("E-mail já cadastrado");
    }
    if (users.hasUserWithRegistration(request.matricula())) {
      throw new BusinessRuleException("Matrícula já cadastrada");
    }
    Usuario user = userMapper.toEntity(request);
    user.setTipo(UserType.SOLICITANTE);
    user.setSenha(passwordEncoder.encode(request.senha()));
    user.setAtivo(true);
    return userMapper.toResponse(users.save(user));
  }

  @Transactional(readOnly = true)
  public TokenResponse login(LoginRequest request) {
    var authentication =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.senha()));
    return tokenService.createToken((Usuario) authentication.getPrincipal());
  }
}
