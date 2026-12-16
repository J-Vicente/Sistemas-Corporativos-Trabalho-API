package com.sistema_corporativos.trabalhoAPI.mapper;

import com.sistema_corporativos.trabalhoAPI.dto.request.RegisterRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.UsuarioCreateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.UsuarioUpdateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.response.UsuarioResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.UsuarioResumoResponse;
import com.sistema_corporativos.trabalhoAPI.model.Setor;
import com.sistema_corporativos.trabalhoAPI.model.Usuario;
import java.util.List;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
    componentModel = "spring",
    uses = SetorMapper.class,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface UsuarioMapper {
  UsuarioResponse toResponse(Usuario user);

  List<UsuarioResponse> toResponseList(List<Usuario> users);

  UsuarioResumoResponse toSummary(Usuario user);

  List<UsuarioResumoResponse> toSummaryList(List<Usuario> users);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "nome", source = "request.nome")
  @Mapping(target = "email", source = "request.email")
  @Mapping(target = "matricula", source = "request.matricula")
  @Mapping(target = "tipo", source = "request.tipo")
  @Mapping(target = "setor", source = "sector")
  @Mapping(target = "senha", ignore = true)
  @Mapping(target = "ativo", ignore = true)
  Usuario toEntity(UsuarioCreateRequest request, Setor sector);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "nome", source = "request.nome")
  @Mapping(target = "email", source = "request.email")
  @Mapping(target = "matricula", source = "request.matricula")
  @Mapping(target = "tipo", ignore = true)
  @Mapping(target = "setor", ignore = true)
  @Mapping(target = "senha", ignore = true)
  @Mapping(target = "ativo", ignore = true)
  Usuario toEntity(RegisterRequest request);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "tipo", ignore = true)
  @Mapping(target = "setor", ignore = true)
  @Mapping(target = "senha", ignore = true)
  @Mapping(target = "ativo", ignore = true)
  void updateEntity(UsuarioUpdateRequest request, @MappingTarget Usuario user);
}
