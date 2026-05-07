package com.vhg.gpp.mapper;

import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.dto.project.ProjectDTO;
import com.vhg.gpp.dto.project.ProjectSummaryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProjectMapper {

    private final MemberMapper memberMapper;

    public ProjectDTO toDTO(Project project) {
        if (project == null) return null;
        return new ProjectDTO(
                project.getId(),
                project.getName(),
                project.getStartDate(),
                project.getEstimatedEndDate(),
                project.getActualEndDate(),
                project.getTotalBudget(),
                project.getDescription(),
                project.getStatus(),
                project.getRiskLevel(),
                memberMapper.toDTO(project.getManager()),
                project.getMembers().stream()
                        .map(memberMapper::toDTO)
                        .collect(Collectors.toSet()),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public ProjectSummaryDTO toSummaryDTO(Project project) {
        if (project == null) return null;
        return new ProjectSummaryDTO(
                project.getId(),
                project.getName(),
                project.getStartDate(),
                project.getEstimatedEndDate(),
                project.getTotalBudget(),
                project.getStatus(),
                project.getRiskLevel(),
                project.getManager() != null ? project.getManager().getName() : null
        );
    }
}
