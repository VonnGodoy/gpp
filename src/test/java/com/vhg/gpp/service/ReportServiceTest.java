package com.vhg.gpp.service;

import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.dto.report.PortfolioReportDTO;
import com.vhg.gpp.repository.ProjectRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    @DisplayName("Gerar relatório do portfólio com dados")
    void generatePortfolioReport_withData() {
        Member manager = Member.builder().id(1L).name("Carlos").role("gerente").projects(new HashSet<>()).build();
        Project closedProject = Project.builder()
                .id(1L).name("P1")
                .startDate(LocalDate.of(2025, 1, 1))
                .estimatedEndDate(LocalDate.of(2025, 4, 1))
                .actualEndDate(LocalDate.of(2025, 4, 1))
                .totalBudget(new BigDecimal("80000"))
                .status(ProjectStatus.ENCERRADO)
                .manager(manager)
                .members(new HashSet<>())
                .build();

        when(projectRepository.countByStatus()).thenReturn(List.of(
                new Object[]{ProjectStatus.EM_ANDAMENTO, 2L},
                new Object[]{ProjectStatus.ENCERRADO, 1L}
        ));
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of(
                new Object[]{ProjectStatus.EM_ANDAMENTO, new BigDecimal("160000")},
                new Object[]{ProjectStatus.ENCERRADO, new BigDecimal("80000")}
        ));
        when(projectRepository.findClosedProjectsWithActualEndDate()).thenReturn(List.of(closedProject));
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(5L);

        PortfolioReportDTO report = reportService.generatePortfolioReport();

        assertThat(report.projectCountByStatus()).containsEntry(ProjectStatus.EM_ANDAMENTO, 2L);
        assertThat(report.totalBudgetByStatus()).containsEntry(ProjectStatus.ENCERRADO, new BigDecimal("80000"));
        assertThat(report.avgDurationOfClosedProjectsDays()).isEqualTo(90.0);
        assertThat(report.totalUniqueMembersAllocated()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Gerar relatório com repositório vazio retorna zeros")
    void generatePortfolioReport_empty() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findClosedProjectsWithActualEndDate()).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(null);

        PortfolioReportDTO report = reportService.generatePortfolioReport();

        assertThat(report.projectCountByStatus()).isEmpty();
        assertThat(report.totalBudgetByStatus()).isEmpty();
        assertThat(report.avgDurationOfClosedProjectsDays()).isNull();
        assertThat(report.totalUniqueMembersAllocated()).isEqualTo(0L);
    }

    @Test
    @DisplayName("Média de duração calculada corretamente com múltiplos projetos")
    void generatePortfolioReport_avgDuration_multipleProjects() {
        Member manager = Member.builder().id(1L).name("Carlos").role("gerente").projects(new HashSet<>()).build();

        // Projeto 1: 90 dias
        Project p1 = Project.builder().id(1L).name("P1")
                .startDate(LocalDate.of(2025, 1, 1))
                .estimatedEndDate(LocalDate.of(2025, 4, 1))
                .actualEndDate(LocalDate.of(2025, 4, 1))
                .totalBudget(new BigDecimal("80000"))
                .status(ProjectStatus.ENCERRADO)
                .manager(manager).members(new HashSet<>()).build();

        // Projeto 2: 30 dias
        Project p2 = Project.builder().id(2L).name("P2")
                .startDate(LocalDate.of(2025, 1, 1))
                .estimatedEndDate(LocalDate.of(2025, 2, 1))
                .actualEndDate(LocalDate.of(2025, 1, 31))
                .totalBudget(new BigDecimal("50000"))
                .status(ProjectStatus.ENCERRADO)
                .manager(manager).members(new HashSet<>()).build();

        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findClosedProjectsWithActualEndDate()).thenReturn(List.of(p1, p2));
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(3L);

        PortfolioReportDTO report = reportService.generatePortfolioReport();

        // p1: 90 dias, p2: 30 dias → média = 60 dias
        assertThat(report.avgDurationOfClosedProjectsDays()).isEqualTo(60.0);
        assertThat(report.totalUniqueMembersAllocated()).isEqualTo(3L);
    }
}
