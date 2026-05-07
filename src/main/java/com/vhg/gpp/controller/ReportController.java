package com.vhg.gpp.controller;

import com.vhg.gpp.dto.report.PortfolioReportDTO;
import com.vhg.gpp.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Relatórios", description = "Relatórios do portfólio de projetos")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/portfolio")
    @Operation(
            summary = "Relatório resumido do portfólio",
            description = "Retorna quantidade de projetos por status, total orçado por status, " +
                          "média de duração dos projetos encerrados e total de membros únicos alocados"
    )
    public ResponseEntity<PortfolioReportDTO> getPortfolioReport() {
        return ResponseEntity.ok(reportService.generatePortfolioReport());
    }
}
