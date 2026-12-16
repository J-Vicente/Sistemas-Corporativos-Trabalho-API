package com.sistema_corporativos.trabalhoAPI.model;

import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.UserType;
import jakarta.persistence.*;
import java.util.Collection;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
public class Usuario implements UserDetails {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 160)
  private String nome;

  @Column(nullable = false, unique = true, length = 180)
  private String email;

  @Column(nullable = false, length = 100)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private String senha;

  @Column(nullable = false, unique = true, length = 30)
  private String matricula;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private UserType tipo;

  @ManyToOne
  @JoinColumn(name = "setor_id")
  private Setor setor;

  @Column(nullable = false)
  private boolean ativo = true;

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + tipo.name()));
  }

  @Override
  public String getPassword() {
    return senha;
  }

  @Override
  public String getUsername() {
    return email;
  }

  @Override
  public boolean isEnabled() {
    return ativo;
  }
}
