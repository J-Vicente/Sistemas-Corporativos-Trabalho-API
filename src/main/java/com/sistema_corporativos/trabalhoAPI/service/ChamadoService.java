package com.sistema_corporativos.trabalhoAPI.service;

import com.sistema_corporativos.trabalhoAPI.dto.request.ChamadoCreateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.InteracaoCreateRequest;
import com.sistema_corporativos.trabalhoAPI.dto.request.ResolverChamadoRequest;
import com.sistema_corporativos.trabalhoAPI.dto.response.ChamadoResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.ChamadoResumoResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.InteracaoResponse;
import com.sistema_corporativos.trabalhoAPI.dto.response.PageResponse;
import com.sistema_corporativos.trabalhoAPI.exception.BusinessRuleException;
import com.sistema_corporativos.trabalhoAPI.exception.ResourceNotFoundException;
import com.sistema_corporativos.trabalhoAPI.mapper.ChamadoMapper;
import com.sistema_corporativos.trabalhoAPI.mapper.InteracaoMapper;
import com.sistema_corporativos.trabalhoAPI.model.Categoria;
import com.sistema_corporativos.trabalhoAPI.model.Chamado;
import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.Priority;
import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.TicketStatus;
import com.sistema_corporativos.trabalhoAPI.model.DomainEnums.UserType;
import com.sistema_corporativos.trabalhoAPI.model.Interacao;
import com.sistema_corporativos.trabalhoAPI.model.Usuario;
import com.sistema_corporativos.trabalhoAPI.repository.CategoriaRepository;
import com.sistema_corporativos.trabalhoAPI.repository.ChamadoRepository;
import com.sistema_corporativos.trabalhoAPI.repository.UsuarioRepository;
import com.sistema_corporativos.trabalhoAPI.security.CurrentUserService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ChamadoService {
  private final ChamadoRepository tickets;
  private final UsuarioRepository users;
  private final CategoriaRepository categories;
  private final ChamadoMapper ticketMapper;
  private final InteracaoMapper interactionMapper;
  private final CurrentUserService currentUserService;

  public ChamadoService(
      ChamadoRepository ticketRepository,
      UsuarioRepository userRepository,
      CategoriaRepository categoryRepository,
      ChamadoMapper ticketMapper,
      InteracaoMapper interactionMapper,
      CurrentUserService currentUserService) {
    tickets = ticketRepository;
    users = userRepository;
    categories = categoryRepository;
    this.ticketMapper = ticketMapper;
    this.interactionMapper = interactionMapper;
    this.currentUserService = currentUserService;
  }

  public ChamadoResponse open(ChamadoCreateRequest request) {
    Usuario requester = currentUserService.getCurrentUser();
    if (requester.getTipo() != UserType.SOLICITANTE) {
      throw new AccessDeniedException("Somente solicitantes podem abrir chamados");
    }
    Categoria category =
        categories
            .findById(request.categoriaId())
            .orElseThrow(() -> new ResourceNotFoundException("Categoria"));
    LocalDateTime openedAt = LocalDateTime.now();
    Chamado ticket = ticketMapper.toEntity(request, requester, category);
    ticket.setStatus(TicketStatus.ABERTO);
    ticket.setDataAbertura(openedAt);
    return ticketMapper.toResponse(tickets.save(ticket));
  }

  @PreAuthorize("hasRole('TECNICO')")
  public ChamadoResponse assign(Long id) {
    Chamado ticket = getTicket(id);
    Usuario technician = currentUserService.getCurrentUser();
    if (ticket.getStatus() != TicketStatus.ABERTO) {
      throw new BusinessRuleException("Somente chamados abertos podem ser assumidos");
    }
    if (technician.getSetor() == null
        || !technician.getSetor().getId().equals(ticket.getCategoria().getSetor().getId())) {
      throw new AccessDeniedException("Técnico não pertence ao setor responsável");
    }
    ticket.setTecnico(technician);
    ticket.setStatus(TicketStatus.EM_ATENDIMENTO);
    return ticketMapper.toResponse(ticket);
  }

  @PreAuthorize("hasRole('TECNICO')")
  public ChamadoResponse resolve(Long id, ResolverChamadoRequest request) {
    Chamado ticket = getTicket(id);
    Usuario technician = currentUserService.getCurrentUser();
    if (ticket.getStatus() != TicketStatus.EM_ATENDIMENTO
        || ticket.getTecnico() == null
        || !ticket.getTecnico().getId().equals(technician.getId())) {
      throw new AccessDeniedException("Somente o técnico responsável pode resolver este chamado");
    }
    if (request.solucao() == null || request.solucao().isBlank()) {
      throw new BusinessRuleException("Solução é obrigatória");
    }
    ticketMapper.updateResolution(request, ticket);
    ticket.setSolucao(request.solucao().trim());
    ticket.setStatus(TicketStatus.RESOLVIDO);
    ticket.setDataFechamento(LocalDateTime.now());
    return ticketMapper.toResponse(ticket);
  }

  @PreAuthorize("hasRole('SOLICITANTE')")
  public ChamadoResponse cancel(Long id) {
    Chamado ticket = getTicket(id);
    Usuario requester = currentUserService.getCurrentUser();
    if (ticket.getStatus() != TicketStatus.ABERTO) {
      throw new BusinessRuleException("Somente chamados abertos podem ser cancelados");
    }
    if (!ticket.getSolicitante().getId().equals(requester.getId())) {
      throw new AccessDeniedException(
          "Somente o solicitante responsável pode cancelar chamado aberto");
    }
    ticket.setStatus(TicketStatus.CANCELADO);
    ticket.setDataFechamento(LocalDateTime.now());
    return ticketMapper.toResponse(ticket);
  }

  @PreAuthorize("hasAnyRole('SOLICITANTE','TECNICO')")
  public InteracaoResponse addInteraction(Long id, InteracaoCreateRequest request) {
    Chamado ticket = getTicket(id);
    Usuario author = currentUserService.getCurrentUser();
    if (ticket.getStatus() == TicketStatus.RESOLVIDO
        || ticket.getStatus() == TicketStatus.CANCELADO) {
      throw new BusinessRuleException("Chamado encerrado não aceita interações");
    }
    boolean isRequester = ticket.getSolicitante().getId().equals(author.getId());
    boolean isAssignedTechnician =
        ticket.getTecnico() != null && ticket.getTecnico().getId().equals(author.getId());
    if (!isRequester && !isAssignedTechnician) {
      throw new AccessDeniedException("Usuário não participa deste chamado");
    }
    if (request.texto() == null || request.texto().isBlank()) {
      throw new BusinessRuleException("Texto é obrigatório");
    }
    Interacao interaction =
        interactionMapper.toEntity(request, ticket, author, LocalDateTime.now());
    ticket.getInteracoes().add(interaction);
    tickets.saveAndFlush(ticket);
    return interactionMapper.toResponse(interaction);
  }

  @Transactional(readOnly = true)
  public ChamadoResponse find(Long id) {
    Chamado ticket = getTicket(id);
    ensureCanView(ticket, currentUserService.getCurrentUser());
    return ticketMapper.toResponse(ticket);
  }

  @Transactional(readOnly = true)
  public PageResponse<ChamadoResumoResponse> list(
      TicketStatus status,
      Priority priority,
      Long sectorId,
      Long categoryId,
      Long requesterId,
      Long technicianId,
      LocalDate startDate,
      LocalDate endDate,
      Pageable pageable) {
    validatePage(pageable);
    if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
      throw new IllegalArgumentException("dataFim deve ser igual ou posterior a dataInicio");
    }
    Usuario currentUser = currentUserService.getCurrentUser();
    boolean restrictToRequester = currentUser.getTipo() == UserType.SOLICITANTE;
    boolean restrictToSector = currentUser.getTipo() == UserType.TECNICO;
    Long requesterScopeId = restrictToRequester ? currentUser.getId() : null;
    Long sectorScopeId =
        restrictToSector && currentUser.getSetor() != null ? currentUser.getSetor().getId() : null;
    if (restrictToRequester) {
      requesterId = currentUser.getId();
    }
    LocalDateTime startDateTime = startDate == null ? null : startDate.atStartOfDay();
    LocalDateTime endDateTime =
        endDate == null ? null : endDate.plusDays(1).atStartOfDay().minusNanos(1);
    return PageResponse.from(
        tickets
            .searchByCriteria(
                status != null,
                status,
                priority != null,
                priority,
                sectorId != null,
                sectorId,
                categoryId != null,
                categoryId,
                requesterId != null,
                requesterId,
                technicianId != null,
                technicianId,
                startDateTime != null,
                startDateTime,
                endDateTime != null,
                endDateTime,
                restrictToRequester,
                requesterScopeId,
                restrictToSector,
                sectorScopeId,
                pageable)
            .map(ticketMapper::toSummary));
  }

  @Transactional(readOnly = true)
  public PageResponse<ChamadoResumoResponse> findByUser(
      Long userId, TicketStatus status, Pageable pageable) {
    validatePage(pageable);
    Usuario currentUser = currentUserService.getCurrentUser();
    if (currentUser.getTipo() != UserType.ADMIN && !currentUser.getId().equals(userId)) {
      throw new AccessDeniedException("Você não pode consultar chamados de outro usuário");
    }
    if (!users.existsById(userId)) {
      throw new ResourceNotFoundException("Usuário");
    }
    return PageResponse.from(
        tickets.findByUser(userId, status != null, status, pageable).map(ticketMapper::toSummary));
  }

  private Chamado getTicket(Long id) {
    return tickets.findById(id).orElseThrow(() -> new ResourceNotFoundException("Chamado"));
  }

  private void ensureCanView(Chamado ticket, Usuario user) {
    if (user.getTipo() == UserType.ADMIN) {
      return;
    }
    if (user.getTipo() == UserType.SOLICITANTE
        && ticket.getSolicitante().getId().equals(user.getId())) {
      return;
    }
    if (user.getTipo() == UserType.TECNICO
        && user.getSetor() != null
        && user.getSetor().getId().equals(ticket.getCategoria().getSetor().getId())) {
      return;
    }
    throw new AccessDeniedException("Você não pode consultar este chamado");
  }

  private void validatePage(Pageable pageable) {
    if (pageable.getPageSize() > 50) {
      throw new IllegalArgumentException("O tamanho máximo da página é 50");
    }
  }
}
