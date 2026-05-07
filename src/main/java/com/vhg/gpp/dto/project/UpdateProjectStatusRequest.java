package com.vhg.gpp.dto.project;

import com.vhg.gpp.domain.enums.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Requisição para atualizar o status de um projeto")
public record UpdateProjectStatusRequest(
        @NotNull(message = "Status é obrigatório")
        @Schema(description = "Novo status do projeto") ProjectStatus status
) {}
