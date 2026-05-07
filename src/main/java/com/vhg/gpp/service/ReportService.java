package com.vhg.gpp.service;

import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.dto.report.PortfolioReportDTO;
import com.vhg.gpp.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public PortfolioReportDTO generatePortfolioReport() {
        Map<ProjectStatus, Long> countByStatus = buildCountByStatus();
        Map<ProjectStatus, BigDecimal> budgetByStatus = buildBudgetByStatus();
        Double avgDuration = calculateAvgDurationOfClosedProjects();
        Long uniqueMembers = projectRepository.countUniqueMembersAllocated();

        return new PortfolioReportDTO(
                countByStatus,
                budgetByStatus,
                avgDuration,
                uniqueMembers != null ? uniqueMembers : 0L
        );
    }

    private Map<ProjectStatus, Long> buildCountByStatus() {
        List<Object[]> results = projectRepository.countByStatus();
        Map<ProjectStatus, Long> map = new EnumMap<>(ProjectStatus.class);
        for (Object[] row : results) {
            map.put((ProjectStatus) row[0], (Long) row[1]);
        }
        return map;
    }

    private Map<ProjectStatus, BigDecimal> buildBudgetByStatus() {
        List<Object[]> results = projectRepository.sumBudgetByStatus();
        Map<ProjectStatus, BigDecimal> map = new EnumMap<>(ProjectStatus.class);
        for (Object[] row : results) {
            map.put((ProjectStatus) row[0], (BigDecimal) row[1]);
        }
        return map;
    }

    private Double calculateAvgDurationOfClosedProjects() {
        List<Project> closedProjects = projectRepository.findClosedProjectsWithActualEndDate();
        if (closedProjects.isEmpty()) {
            return null;
        }
        double avg = closedProjects.stream()
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getStartDate(), p.getActualEndDate()))
                .average()
                .orElse(0.0);
        return avg;
    }
}
