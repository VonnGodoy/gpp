package com.vhg.gpp.mapper;

import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.domain.enums.RiskLevel;
import com.vhg.gpp.dto.project.ProjectDTO;
import com.vhg.gpp.dto.project.ProjectSummaryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectMapperTest {

    private ProjectMapper projectMapper;
    private Member manager;
    private Project project;

    @BeforeEach
    void setUp() {
        projectMapper = new ProjectMapper(new MemberMapper());

        manager = Member.builder()
                .id(1L).externalId("ext-001").name("Carlos").role("gerente")
                .projects(new HashSet<>()).build();

        project = Project.builder()
                .id(1L).name("Projeto Teste")
                .startDate(LocalDate.of(2025, 1, 1))
                .estimatedEndDate(LocalDate.of(2025, 4, 1))
                .totalBudget(new BigDecimal("80000"))
                .status(ProjectStatus.EM_ANALISE)
                .manager(manager)
                .members(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("toDTO converte Project para ProjectDTO com risco calculado")
    void toDTO_success() {
        ProjectDTO dto = projectMapper.toDTO(project);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.name()).isEqualTo("Projeto Teste");
        assertThat(dto.status()).isEqualTo(ProjectStatus.EM_ANALISE);
        assertThat(dto.riskLevel()).isEqualTo(RiskLevel.BAIXO);
        assertThat(dto.manager().name()).isEqualTo("Carlos");
        assertThat(dto.members()).isEmpty();
    }

    @Test
    @DisplayName("toDTO com null retorna null")
    void toDTO_null_returnsNull() {
        assertThat(projectMapper.toDTO(null)).isNull();
    }

    @Test
    @DisplayName("toSummaryDTO converte Project para ProjectSummaryDTO")
    void toSummaryDTO_success() {
        ProjectSummaryDTO dto = projectMapper.toSummaryDTO(project);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.name()).isEqualTo("Projeto Teste");
        assertThat(dto.riskLevel()).isEqualTo(RiskLevel.BAIXO);
        assertThat(dto.managerName()).isEqualTo("Carlos");
    }

    @Test
    @DisplayName("toSummaryDTO com null retorna null")
    void toSummaryDTO_null_returnsNull() {
        assertThat(projectMapper.toSummaryDTO(null)).isNull();
    }

    @Test
    @DisplayName("toDTO com projeto de alto risco retorna ALTO")
    void toDTO_highRisk() {
        project.setTotalBudget(new BigDecimal("600000"));
        ProjectDTO dto = projectMapper.toDTO(project);
        assertThat(dto.riskLevel()).isEqualTo(RiskLevel.ALTO);
    }
}
