package com.vhg.gpp.dto.report;

import com.vhg.gpp.domain.enums.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Map;

@Schema(description = "Relatório resumido do portfólio de projetos")
public record PortfolioReportDTO(
        @Schema(description = "Quantidade de projetos por status") Map<ProjectStatus, Long> projectCountByStatus,
        @Schema(description = "Total orçado por status") Map<ProjectStatus, BigDecimal> totalBudgetByStatus,
        @Schema(description = "Média de duração (em dias) dos projetos encerrados") Double avgDurationOfClosedProjectsDays,
        @Schema(description = "Total de membros únicos alocados") Long totalUniqueMembersAllocated
) {}
