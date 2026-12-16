package com.sistema_corporativos.trabalhoAPI.mapper;

import com.sistema_corporativos.trabalhoAPI.dto.request.SetorCreateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.SetorUpdateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.response.SetorResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.SetorResumoResponse;
import com.sistema_corporativos.trabalhoAPI.model.Setor;
import java.util.List;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface SetorMapper {
  SetorResponse toResponse(Setor sector);

  List<SetorResponse> toResponseList(List<Setor> sectors);

  SetorResumoResponse toSummary(Setor sector);

  List<SetorResumoResponse> toSummaryList(List<Setor> sectors);

  Setor toEntity(SetorCreateRequest request);

  @Mapping(target = "id", ignore = true)
  void updateEntity(SetorUpdateRequest request, @MappingTarget Setor sector);
}
