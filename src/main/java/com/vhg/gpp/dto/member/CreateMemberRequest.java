package com.vhg.gpp.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Requisição para criar um membro via API externa")
public record CreateMemberRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Schema(description = "Nome do membro") String name,

        @NotBlank(message = "Cargo é obrigatório")
        @Schema(description = "Cargo/atribuição do membro (ex: funcionário, gerente)") String role
) {}
