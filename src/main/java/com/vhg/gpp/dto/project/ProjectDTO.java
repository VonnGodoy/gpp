package com.vhg.gpp.dto.project;

import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.domain.enums.RiskLevel;
import com.vhg.gpp.dto.member.MemberDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Schema(description = "Dados completos de um projeto")
public record ProjectDTO(
        @Schema(description = "ID do projeto") Long id,
        @Schema(description = "Nome do projeto") String name,
        @Schema(description = "Data de início") LocalDate startDate,
        @Schema(description = "Previsão de término") LocalDate estimatedEndDate,
        @Schema(description = "Data real de término") LocalDate actualEndDate,
        @Schema(description = "Orçamento total") BigDecimal totalBudget,
        @Schema(description = "Descrição") String description,
        @Schema(description = "Status atual") ProjectStatus status,
        @Schema(description = "Classificação de risco calculada dinamicamente") RiskLevel riskLevel,
        @Schema(description = "Gerente responsável") MemberDTO manager,
        @Schema(description = "Membros alocados") Set<MemberDTO> members,
        @Schema(description = "Data de criação") LocalDateTime createdAt,
        @Schema(description = "Data de atualização") LocalDateTime updatedAt
) {}
