package com.vhg.gpp.dto.project;

import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.domain.enums.RiskLevel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Resumo de um projeto para listagem")
public record ProjectSummaryDTO(
        @Schema(description = "ID do projeto") Long id,
        @Schema(description = "Nome do projeto") String name,
        @Schema(description = "Data de início") LocalDate startDate,
        @Schema(description = "Previsão de término") LocalDate estimatedEndDate,
        @Schema(description = "Orçamento total") BigDecimal totalBudget,
        @Schema(description = "Status atual") ProjectStatus status,
        @Schema(description = "Classificação de risco") RiskLevel riskLevel,
        @Schema(description = "Nome do gerente") String managerName
) {}
