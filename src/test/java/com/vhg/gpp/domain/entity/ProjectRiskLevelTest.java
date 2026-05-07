package com.vhg.gpp.domain.entity;

import com.vhg.gpp.domain.enums.RiskLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectRiskLevelTest {

    private Project buildProject(BigDecimal budget, LocalDate start, LocalDate end) {
        return Project.builder()
                .name("Test")
                .totalBudget(budget)
                .startDate(start)
                .estimatedEndDate(end)
                .build();
    }

    @Test
    @DisplayName("Baixo risco: orçamento até 100k e prazo <= 3 meses")
    void testLowRisk() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 4, 1); // exatamente 3 meses
        Project project = buildProject(new BigDecimal("100000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    @DisplayName("Baixo risco: orçamento abaixo de 100k e prazo menor que 3 meses")
    void testLowRiskSmallBudgetShortDuration() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 2, 15);
        Project project = buildProject(new BigDecimal("50000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    @DisplayName("Médio risco: orçamento entre 100k e 500k")
    void testMediumRiskByBudget() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 3, 15); // menos de 3 meses
        Project project = buildProject(new BigDecimal("200000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Médio risco: prazo entre 3 e 6 meses")
    void testMediumRiskByDuration() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 5, 1); // 4 meses
        Project project = buildProject(new BigDecimal("80000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Alto risco: orçamento acima de 500k")
    void testHighRiskByBudget() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 3, 1);
        Project project = buildProject(new BigDecimal("600000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.ALTO);
    }

    @Test
    @DisplayName("Alto risco: prazo superior a 6 meses")
    void testHighRiskByDuration() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 8, 1); // 7 meses
        Project project = buildProject(new BigDecimal("50000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.ALTO);
    }

    @Test
    @DisplayName("Alto risco: orçamento acima de 500k E prazo superior a 6 meses")
    void testHighRiskBoth() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 9, 1);
        Project project = buildProject(new BigDecimal("700000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.ALTO);
    }

    @Test
    @DisplayName("Limite exato: orçamento 100.001 é médio risco")
    void testBoundary_mediumBudget() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 2, 1); // 1 mês
        Project project = buildProject(new BigDecimal("100001"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Limite exato: orçamento 500.000 é médio risco")
    void testBoundary_maxMediumBudget() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 2, 1); // 1 mês
        Project project = buildProject(new BigDecimal("500000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    @DisplayName("Limite exato: prazo de exatamente 6 meses é médio risco")
    void testBoundary_sixMonths() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 7, 1); // exatamente 6 meses
        Project project = buildProject(new BigDecimal("50000"), start, end);
        assertThat(project.getRiskLevel()).isEqualTo(RiskLevel.MEDIO);
    }
}
