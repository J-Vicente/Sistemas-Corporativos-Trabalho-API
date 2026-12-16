package com.sistema_corporativos.trabalhoAPI.mapper;

import com.sistema_corporativos.trabalhoAPI.dto.request.CategoriaCreateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.CategoriaUpdateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.response.CategoriaResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.CategoriaResumoResponse;
import com.sistema_corporativos.trabalhoAPI.model.Categoria;
import com.sistema_corporativos.trabalhoAPI.model.Setor;
import java.util.List;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
    componentModel = "spring",
    uses = SetorMapper.class,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CategoriaMapper {
  CategoriaResponse toResponse(Categoria category);

  List<CategoriaResponse> toResponseList(List<Categoria> categories);

  CategoriaResumoResponse toSummary(Categoria category);

  List<CategoriaResumoResponse> toSummaryList(List<Categoria> categories);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "nome", source = "request.nome")
  @Mapping(target = "descricao", source = "request.descricao")
  @Mapping(target = "setor", source = "sector")
  Categoria toEntity(CategoriaCreateRequest request, Setor sector);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "setor", ignore = true)
  void updateEntity(CategoriaUpdateRequest request, @MappingTarget Categoria category);
}
