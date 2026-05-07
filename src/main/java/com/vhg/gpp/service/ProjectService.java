package com.vhg.gpp.service;

import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.domain.enums.ProjectStatus;
import com.vhg.gpp.dto.project.*;
import com.vhg.gpp.exception.BusinessException;
import com.vhg.gpp.exception.InvalidStatusTransitionException;
import com.vhg.gpp.exception.ResourceNotFoundException;
import com.vhg.gpp.mapper.ProjectMapper;
import com.vhg.gpp.repository.MemberRepository;
import com.vhg.gpp.repository.ProjectRepository;
import com.vhg.gpp.repository.specification.ProjectSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private static final int MAX_MEMBERS_PER_PROJECT = 10;
    private static final int MIN_MEMBERS_PER_PROJECT = 1;
    private static final int MAX_ACTIVE_PROJECTS_PER_MEMBER = 3;

    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;
    private final ProjectMapper projectMapper;

    @Transactional
    public ProjectDTO createProject(CreateProjectRequest request) {
        Member manager = memberService.findMemberById(request.managerId());

        Project project = Project.builder()
                .name(request.name())
                .startDate(request.startDate())
                .estimatedEndDate(request.estimatedEndDate())
                .actualEndDate(request.actualEndDate())
                .totalBudget(request.totalBudget())
                .description(request.description())
                .status(ProjectStatus.EM_ANALISE)
                .manager(manager)
                .build();

        Project saved = projectRepository.save(project);
        log.info("Projeto criado com id: {}", saved.getId());
        return projectMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public Page<ProjectSummaryDTO> listProjects(
            String name,
            ProjectStatus status,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            Long managerId,
            Pageable pageable
    ) {
        Specification<Project> spec = ProjectSpecification.withFilters(
                name, status, startDateFrom, startDateTo, managerId);
        return projectRepository.findAll(spec, pageable)
                .map(projectMapper::toSummaryDTO);
    }

    @Transactional(readOnly = true)
    public ProjectDTO getProjectById(Long id) {
        Project project = findProjectById(id);
        return projectMapper.toDTO(project);
    }

    @Transactional
    public ProjectDTO updateProject(Long id, UpdateProjectRequest request) {
        Project project = findProjectById(id);
        Member manager = memberService.findMemberById(request.managerId());

        project.setName(request.name());
        project.setStartDate(request.startDate());
        project.setEstimatedEndDate(request.estimatedEndDate());
        project.setActualEndDate(request.actualEndDate());
        project.setTotalBudget(request.totalBudget());
        project.setDescription(request.description());
        project.setManager(manager);

        return projectMapper.toDTO(projectRepository.save(project));
    }

    @Transactional
    public ProjectDTO updateProjectStatus(Long id, UpdateProjectStatusRequest request) {
        Project project = findProjectById(id);
        ProjectStatus newStatus = request.status();

        if (!project.getStatus().canTransitionTo(newStatus)) {
            throw new InvalidStatusTransitionException(project.getStatus(), newStatus);
        }

        project.setStatus(newStatus);
        return projectMapper.toDTO(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long id) {
        Project project = findProjectById(id);

        if (project.getStatus().isDeletionForbidden()) {
            throw new BusinessException(
                    "Projeto com status '" + project.getStatus() + "' não pode ser excluído.");
        }

        projectRepository.delete(project);
        log.info("Projeto excluído: {}", id);
    }

    @Transactional
    public ProjectDTO addMemberToProject(Long projectId, Long memberId) {
        Project project = findProjectById(projectId);
        Member member = memberService.findMemberById(memberId);

        if (!member.isFuncionario()) {
            throw new BusinessException(
                    "Apenas membros com atribuição 'funcionário' podem ser associados a projetos.");
        }

        if (project.getMembers().contains(member)) {
            throw new BusinessException("Membro já está associado a este projeto.");
        }

        if (project.getMembers().size() >= MAX_MEMBERS_PER_PROJECT) {
            throw new BusinessException(
                    "Projeto já atingiu o limite máximo de " + MAX_MEMBERS_PER_PROJECT + " membros.");
        }

        long activeProjects = memberRepository.countActiveProjectsByMemberId(memberId);
        if (activeProjects >= MAX_ACTIVE_PROJECTS_PER_MEMBER) {
            throw new BusinessException(
                    "Membro já está alocado em " + MAX_ACTIVE_PROJECTS_PER_MEMBER +
                    " projetos ativos. Não é possível alocar em mais projetos.");
        }

        project.getMembers().add(member);
        return projectMapper.toDTO(projectRepository.save(project));
    }

    @Transactional
    public ProjectDTO removeMemberFromProject(Long projectId, Long memberId) {
        Project project = findProjectById(projectId);
        Member member = memberService.findMemberById(memberId);

        if (!project.getMembers().contains(member)) {
            throw new BusinessException("Membro não está associado a este projeto.");
        }

        if (project.getMembers().size() <= MIN_MEMBERS_PER_PROJECT) {
            throw new BusinessException(
                    "Projeto deve ter no mínimo " + MIN_MEMBERS_PER_PROJECT + " membro alocado.");
        }

        project.getMembers().remove(member);
        return projectMapper.toDTO(projectRepository.save(project));
    }

    private Project findProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));
    }
}
