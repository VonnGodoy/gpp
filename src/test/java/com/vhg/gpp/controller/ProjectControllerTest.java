package com.vhg.gpp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.domain.enums.RiskLevel;
import com.vhg.gpp.dto.member.MemberDTO;
import com.vhg.gpp.dto.project.*;
import com.vhg.gpp.exception.BusinessException;
import com.vhg.gpp.exception.InvalidStatusTransitionException;
import com.vhg.gpp.exception.ResourceNotFoundException;
import com.vhg.gpp.exception.handler.GlobalExceptionHandler;
import com.vhg.gpp.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private ProjectService projectService;

    @InjectMocks
    private ProjectController projectController;

    private ProjectDTO projectDTO;
    private ProjectSummaryDTO summaryDTO;
    private MemberDTO managerDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(projectController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        managerDTO = new MemberDTO(1L, "ext-001", "Carlos Silva", "gerente");

        projectDTO = new ProjectDTO(
                1L, "Projeto Teste",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 4, 1),
                null,
                new BigDecimal("80000"),
                "Descrição",
                ProjectStatus.EM_ANALISE,
                RiskLevel.BAIXO,
                managerDTO,
                Set.of(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        summaryDTO = new ProjectSummaryDTO(
                1L, "Projeto Teste",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 4, 1),
                new BigDecimal("80000"),
                ProjectStatus.EM_ANALISE,
                RiskLevel.BAIXO,
                "Carlos Silva"
        );
    }

    @Test
    @DisplayName("POST /projects - criar projeto retorna 201")
    void createProject_returns201() throws Exception {
        CreateProjectRequest request = new CreateProjectRequest(
                "Projeto Teste", LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 4, 1), null,
                new BigDecimal("80000"), "Descrição", 1L);

        when(projectService.createProject(any())).thenReturn(projectDTO);

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Projeto Teste"))
                .andExpect(jsonPath("$.status").value("EM_ANALISE"));
    }

    @Test
    @DisplayName("POST /projects - campos obrigatórios ausentes retorna 400")
    void createProject_missingFields_returns400() throws Exception {
        String invalidBody = "{}";

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /projects - listar projetos retorna 200 com paginação")
    void listProjects_returns200() throws Exception {
        when(projectService.listProjects(any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(summaryDTO), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("Projeto Teste"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /projects - filtro por status")
    void listProjects_withStatusFilter() throws Exception {
        when(projectService.listProjects(any(), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(summaryDTO), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/projects").param("status", "EM_ANALISE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("EM_ANALISE"));

        verify(projectService).listProjects(
                any(),
                eq(ProjectStatus.EM_ANALISE),
                any(),
                any(),
                any(),
                any());
    }

    @Test
    @DisplayName("GET /projects/{id} - buscar por ID existente retorna 200")
    void getProjectById_found_returns200() throws Exception {
        when(projectService.getProjectById(1L)).thenReturn(projectDTO);

        mockMvc.perform(get("/api/v1/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.riskLevel").value("BAIXO"));
    }

    @Test
    @DisplayName("GET /projects/{id} - ID inexistente retorna 404")
    void getProjectById_notFound_returns404() throws Exception {
        when(projectService.getProjectById(99L))
                .thenThrow(new ResourceNotFoundException("Projeto", 99L));

        mockMvc.perform(get("/api/v1/projects/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    @DisplayName("PUT /projects/{id} - atualizar projeto retorna 200")
    void updateProject_returns200() throws Exception {
        UpdateProjectRequest request = new UpdateProjectRequest(
                "Projeto Atualizado", LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 6, 1), null,
                new BigDecimal("120000"), "Nova descrição", 1L);

        when(projectService.updateProject(eq(1L), any())).thenReturn(projectDTO);

        mockMvc.perform(put("/api/v1/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /projects/{id}/status - transição válida retorna 200")
    void updateStatus_validTransition_returns200() throws Exception {
        UpdateProjectStatusRequest request = new UpdateProjectStatusRequest(ProjectStatus.ANALISE_REALIZADA);
        when(projectService.updateProjectStatus(eq(1L), any())).thenReturn(projectDTO);

        mockMvc.perform(patch("/api/v1/projects/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /projects/{id}/status - transição inválida retorna 422")
    void updateStatus_invalidTransition_returns422() throws Exception {
        UpdateProjectStatusRequest request = new UpdateProjectStatusRequest(ProjectStatus.ENCERRADO);
        when(projectService.updateProjectStatus(eq(1L), any()))
                .thenThrow(new InvalidStatusTransitionException(ProjectStatus.EM_ANALISE, ProjectStatus.ENCERRADO));

        mockMvc.perform(patch("/api/v1/projects/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Erro de regra de negócio"));
    }

    @Test
    @DisplayName("DELETE /projects/{id} - excluir projeto retorna 204")
    void deleteProject_returns204() throws Exception {
        doNothing().when(projectService).deleteProject(1L);

        mockMvc.perform(delete("/api/v1/projects/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /projects/{id} - projeto com status proibido retorna 422")
    void deleteProject_forbiddenStatus_returns422() throws Exception {
        doThrow(new BusinessException("Projeto com status 'INICIADO' não pode ser excluído."))
                .when(projectService).deleteProject(1L);

        mockMvc.perform(delete("/api/v1/projects/1"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /projects/{id}/members/{memberId} - associar membro retorna 200")
    void addMember_returns200() throws Exception {
        when(projectService.addMemberToProject(1L, 2L)).thenReturn(projectDTO);

        mockMvc.perform(post("/api/v1/projects/1/members/2"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /projects/{id}/members/{memberId} - membro não funcionário retorna 422")
    void addMember_notFuncionario_returns422() throws Exception {
        when(projectService.addMemberToProject(1L, 1L))
                .thenThrow(new BusinessException("Apenas membros com atribuição 'funcionário' podem ser associados."));

        mockMvc.perform(post("/api/v1/projects/1/members/1"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("DELETE /projects/{id}/members/{memberId} - remover membro retorna 200")
    void removeMember_returns200() throws Exception {
        when(projectService.removeMemberFromProject(1L, 2L)).thenReturn(projectDTO);

        mockMvc.perform(delete("/api/v1/projects/1/members/2"))
                .andExpect(status().isOk());
    }
}
