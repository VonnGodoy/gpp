package com.vhg.gpp.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Requisição para atualizar um projeto")
public record UpdateProjectRequest(

        @NotBlank(message = "Nome é obrigatório")
        @Schema(description = "Nome do projeto") String name,

        @NotNull(message = "Data de início é obrigatória")
        @Schema(description = "Data de início") LocalDate startDate,

        @NotNull(message = "Previsão de término é obrigatória")
        @Schema(description = "Previsão de término") LocalDate estimatedEndDate,

        @Schema(description = "Data real de término") LocalDate actualEndDate,

        @NotNull(message = "Orçamento total é obrigatório")
        @DecimalMin(value = "0.01", message = "Orçamento deve ser maior que zero")
        @Schema(description = "Orçamento total") BigDecimal totalBudget,

        @Schema(description = "Descrição do projeto") String description,

        @NotNull(message = "ID do gerente responsável é obrigatório")
        @Schema(description = "ID interno do gerente responsável") Long managerId
) {}
