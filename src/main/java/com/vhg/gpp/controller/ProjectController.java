package com.vhg.gpp.controller;

import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.dto.project.*;
import com.vhg.gpp.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Projetos", description = "CRUD completo e gerenciamento do ciclo de vida de projetos")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "Criar projeto")
    public ResponseEntity<ProjectDTO> createProject(@Valid @RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @GetMapping
    @Operation(summary = "Listar projetos com paginação e filtros")
    public ResponseEntity<Page<ProjectSummaryDTO>> listProjects(
            @Parameter(description = "Filtrar por nome (parcial)") @RequestParam(required = false) String name,
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) ProjectStatus status,
            @Parameter(description = "Data de início a partir de") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateFrom,
            @Parameter(description = "Data de início até") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateTo,
            @Parameter(description = "Filtrar por ID do gerente") @RequestParam(required = false) Long managerId,
            @PageableDefault(size = 10, sort = "name") Pageable pageable
    ) {
        return ResponseEntity.ok(
                projectService.listProjects(name, status, startDateFrom, startDateTo, managerId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID")
    public ResponseEntity<ProjectDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar projeto")
    public ResponseEntity<ProjectDTO> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status do projeto",
               description = "Atualiza o status respeitando a sequência lógica definida")
    public ResponseEntity<ProjectDTO> updateProjectStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProjectStatusRequest request) {
        return ResponseEntity.ok(projectService.updateProjectStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir projeto",
               description = "Projetos com status INICIADO, EM_ANDAMENTO ou ENCERRADO não podem ser excluídos")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{projectId}/members/{memberId}")
    @Operation(summary = "Associar membro ao projeto",
               description = "Apenas membros com atribuição 'funcionário' podem ser associados")
    public ResponseEntity<ProjectDTO> addMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId) {
        return ResponseEntity.ok(projectService.addMemberToProject(projectId, memberId));
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    @Operation(summary = "Remover membro do projeto")
    public ResponseEntity<ProjectDTO> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId) {
        return ResponseEntity.ok(projectService.removeMemberFromProject(projectId, memberId));
    }
}
