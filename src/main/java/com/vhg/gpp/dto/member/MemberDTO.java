package com.vhg.gpp.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de um membro")
public record MemberDTO(
        @Schema(description = "ID interno") Long id,
        @Schema(description = "ID externo (API mock)") String externalId,
        @Schema(description = "Nome do membro") String name,
        @Schema(description = "Cargo/atribuição") String role
) {}
