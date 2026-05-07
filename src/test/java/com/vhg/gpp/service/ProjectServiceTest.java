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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberService memberService;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectService projectService;

    private Member manager;
    private Member funcionario;
    private Project project;

    @BeforeEach
    void setUp() {
        manager = Member.builder()
                .id(1L)
                .externalId("ext-001")
                .name("Carlos Silva")
                .role("gerente")
                .projects(new HashSet<>())
                .build();

        funcionario = Member.builder()
                .id(2L)
                .externalId("ext-002")
                .name("Ana Souza")
                .role("funcionário")
                .projects(new HashSet<>())
                .build();

        project = Project.builder()
                .id(1L)
                .name("Projeto Teste")
                .startDate(LocalDate.of(2025, 1, 1))
                .estimatedEndDate(LocalDate.of(2025, 4, 1))
                .totalBudget(new BigDecimal("80000"))
                .status(ProjectStatus.EM_ANALISE)
                .manager(manager)
                .members(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Criar projeto com sucesso")
    void createProject_success() {
        CreateProjectRequest request = new CreateProjectRequest(
                "Projeto Teste", LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 4, 1), null,
                new BigDecimal("80000"), "Descrição", 1L);

        when(memberService.findMemberById(1L)).thenReturn(manager);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

        ProjectDTO result = projectService.createProject(request);

        assertThat(result).isNotNull();
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Excluir projeto com status EM_ANALISE deve funcionar")
    void deleteProject_allowedStatus() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(project);
    }

    @Test
    @DisplayName("Excluir projeto com status INICIADO deve lançar exceção")
    void deleteProject_forbiddenStatus_iniciado() {
        project.setStatus(ProjectStatus.INICIADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.deleteProject(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não pode ser excluído");
    }

    @Test
    @DisplayName("Excluir projeto com status EM_ANDAMENTO deve lançar exceção")
    void deleteProject_forbiddenStatus_emAndamento() {
        project.setStatus(ProjectStatus.EM_ANDAMENTO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.deleteProject(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("Excluir projeto com status ENCERRADO deve lançar exceção")
    void deleteProject_forbiddenStatus_encerrado() {
        project.setStatus(ProjectStatus.ENCERRADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.deleteProject(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("Atualizar status com transição válida")
    void updateStatus_validTransition() {
        UpdateProjectStatusRequest request = new UpdateProjectStatusRequest(ProjectStatus.ANALISE_REALIZADA);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

        ProjectDTO result = projectService.updateProjectStatus(1L, request);

        assertThat(result).isNotNull();
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.ANALISE_REALIZADA);
    }

    @Test
    @DisplayName("Atualizar status com transição inválida deve lançar exceção")
    void updateStatus_invalidTransition() {
        UpdateProjectStatusRequest request = new UpdateProjectStatusRequest(ProjectStatus.ENCERRADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.updateProjectStatus(1L, request))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("Qualquer status pode transicionar para CANCELADO")
    void updateStatus_toCancelled() {
        UpdateProjectStatusRequest request = new UpdateProjectStatusRequest(ProjectStatus.CANCELADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

        projectService.updateProjectStatus(1L, request);

        assertThat(project.getStatus()).isEqualTo(ProjectStatus.CANCELADO);
    }

    @Test
    @DisplayName("Adicionar membro funcionário ao projeto com sucesso")
    void addMember_success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);
        when(memberRepository.countActiveProjectsByMemberId(2L)).thenReturn(0L);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

        projectService.addMemberToProject(1L, 2L);

        assertThat(project.getMembers()).contains(funcionario);
    }

    @Test
    @DisplayName("Adicionar membro gerente ao projeto deve lançar exceção")
    void addMember_notFuncionario() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(1L)).thenReturn(manager);

        assertThatThrownBy(() -> projectService.addMemberToProject(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("funcionário");
    }

    @Test
    @DisplayName("Adicionar membro já alocado em 3 projetos deve lançar exceção")
    void addMember_maxActiveProjects() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);
        when(memberRepository.countActiveProjectsByMemberId(2L)).thenReturn(3L);

        assertThatThrownBy(() -> projectService.addMemberToProject(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3 projetos ativos");
    }

    @Test
    @DisplayName("Adicionar membro quando projeto já tem 10 membros deve lançar exceção")
    void addMember_maxMembersPerProject() {
        Set<Member> members = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            members.add(Member.builder().id((long) (i + 10)).role("funcionário").projects(new HashSet<>()).build());
        }
        project.setMembers(members);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);

        assertThatThrownBy(() -> projectService.addMemberToProject(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("limite máximo");
    }

    @Test
    @DisplayName("Remover membro do projeto com sucesso")
    void removeMember_success() {
        project.getMembers().add(funcionario);
        Member outro = Member.builder().id(3L).role("funcionário").projects(new HashSet<>()).build();
        project.getMembers().add(outro);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

        projectService.removeMemberFromProject(1L, 2L);

        assertThat(project.getMembers()).doesNotContain(funcionario);
    }

    @Test
    @DisplayName("Remover único membro do projeto deve lançar exceção")
    void removeMember_lastMember() {
        project.getMembers().add(funcionario);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);

        assertThatThrownBy(() -> projectService.removeMemberFromProject(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("mínimo");
    }

    @Test
    @DisplayName("Buscar projeto inexistente deve lançar ResourceNotFoundException")
    void getProject_notFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Atualizar projeto com sucesso")
    void updateProject_success() {
        UpdateProjectRequest request = new UpdateProjectRequest(
                "Novo Nome", LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 8, 1), null,
                new BigDecimal("200000"), "Nova desc", 1L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(1L)).thenReturn(manager);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

        ProjectDTO result = projectService.updateProject(1L, request);

        assertThat(result).isNotNull();
        assertThat(project.getName()).isEqualTo("Novo Nome");
        assertThat(project.getTotalBudget()).isEqualTo(new BigDecimal("200000"));
        verify(projectRepository).save(project);
    }

    @Test
    @DisplayName("Atualizar projeto inexistente deve lançar ResourceNotFoundException")
    void updateProject_notFound() {
        UpdateProjectRequest request = new UpdateProjectRequest(
                "Nome", LocalDate.now(), LocalDate.now().plusMonths(3),
                null, new BigDecimal("50000"), null, 1L);

        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.updateProject(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Excluir projeto com status ANALISE_REALIZADA deve funcionar")
    void deleteProject_analiseRealizada_allowed() {
        project.setStatus(ProjectStatus.ANALISE_REALIZADA);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(project);
    }

    @Test
    @DisplayName("Excluir projeto com status CANCELADO deve funcionar")
    void deleteProject_cancelado_allowed() {
        project.setStatus(ProjectStatus.CANCELADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(project);
    }

    @Test
    @DisplayName("Adicionar membro já associado ao projeto deve lançar exceção")
    void addMember_alreadyAssociated() {
        project.getMembers().add(funcionario);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);

        assertThatThrownBy(() -> projectService.addMemberToProject(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("já está associado");
    }

    @Test
    @DisplayName("Remover membro não associado ao projeto deve lançar exceção")
    void removeMember_notAssociated() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberService.findMemberById(2L)).thenReturn(funcionario);

        assertThatThrownBy(() -> projectService.removeMemberFromProject(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não está associado");
    }

    @Test
    @DisplayName("Transição de CANCELADO para qualquer status deve lançar exceção")
    void updateStatus_fromCancelled_throws() {
        project.setStatus(ProjectStatus.CANCELADO);
        UpdateProjectStatusRequest request = new UpdateProjectStatusRequest(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.updateProjectStatus(1L, request))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("Toda a sequência de status pode ser percorrida")
    void updateStatus_fullSequence() {
        ProjectStatus[] sequence = {
            ProjectStatus.ANALISE_REALIZADA,
            ProjectStatus.ANALISE_APROVADA,
            ProjectStatus.INICIADO,
            ProjectStatus.PLANEJADO,
            ProjectStatus.EM_ANDAMENTO,
            ProjectStatus.ENCERRADO
        };

        for (ProjectStatus next : sequence) {
            when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
            when(projectRepository.save(any(Project.class))).thenReturn(project);
            when(projectMapper.toDTO(any(Project.class))).thenReturn(mock(ProjectDTO.class));

            projectService.updateProjectStatus(1L, new UpdateProjectStatusRequest(next));
            assertThat(project.getStatus()).isEqualTo(next);
        }
    }

    @Test
    @DisplayName("Criar projeto com gerente inexistente deve lançar exceção")
    void createProject_managerNotFound() {
        CreateProjectRequest request = new CreateProjectRequest(
                "Projeto", LocalDate.now(), LocalDate.now().plusMonths(2),
                null, new BigDecimal("50000"), null, 99L);

        when(memberService.findMemberById(99L))
                .thenThrow(new ResourceNotFoundException("Membro", 99L));

        assertThatThrownBy(() -> projectService.createProject(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
