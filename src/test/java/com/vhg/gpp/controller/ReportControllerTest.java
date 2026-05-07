package com.vhg.gpp.controller;

import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.dto.report.PortfolioReportDTO;
import com.vhg.gpp.exception.handler.GlobalExceptionHandler;
import com.vhg.gpp.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(reportController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /reports/portfolio - retorna relatório 200")
    void getPortfolioReport_returns200() throws Exception {
        PortfolioReportDTO report = new PortfolioReportDTO(
                Map.of(ProjectStatus.EM_ANDAMENTO, 2L, ProjectStatus.ENCERRADO, 1L),
                Map.of(ProjectStatus.EM_ANDAMENTO, new BigDecimal("160000")),
                90.0,
                5L
        );
        when(reportService.generatePortfolioReport()).thenReturn(report);

        mockMvc.perform(get("/api/v1/reports/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUniqueMembersAllocated").value(5))
                .andExpect(jsonPath("$.avgDurationOfClosedProjectsDays").value(90.0));
    }

    @Test
    @DisplayName("GET /reports/portfolio - relatório vazio retorna 200 com zeros")
    void getPortfolioReport_empty_returns200() throws Exception {
        PortfolioReportDTO report = new PortfolioReportDTO(Map.of(), Map.of(), null, 0L);
        when(reportService.generatePortfolioReport()).thenReturn(report);

        mockMvc.perform(get("/api/v1/reports/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUniqueMembersAllocated").value(0));
    }
}
