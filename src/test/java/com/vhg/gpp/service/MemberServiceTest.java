package com.vhg.gpp.service;

import com.vhg.gpp.client.MemberApiClient;
import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.dto.member.CreateMemberRequest;
import com.vhg.gpp.dto.member.ExternalMemberDTO;
import com.vhg.gpp.dto.member.MemberDTO;
import com.vhg.gpp.exception.ResourceNotFoundException;
import com.vhg.gpp.mapper.MemberMapper;
import com.vhg.gpp.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberApiClient memberApiClient;

    @Mock
    private MemberMapper memberMapper;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("Criar membro com sucesso via API externa")
    void createMember_success() {
        CreateMemberRequest request = new CreateMemberRequest("Ana Souza", "funcionário");
        ExternalMemberDTO external = new ExternalMemberDTO("ext-002", "Ana Souza", "funcionário");
        Member member = Member.builder()
                .id(1L).externalId("ext-002").name("Ana Souza").role("funcionário")
                .projects(new HashSet<>()).build();
        MemberDTO dto = new MemberDTO(1L, "ext-002", "Ana Souza", "funcionário");

        when(memberApiClient.createMember(request)).thenReturn(external);
        when(memberRepository.save(any(Member.class))).thenReturn(member);
        when(memberMapper.toDTO(member)).thenReturn(dto);

        MemberDTO result = memberService.createMember(request);

        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Ana Souza");
        verify(memberApiClient).createMember(request);
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    @DisplayName("Listar todos os membros")
    void getAllMembers_success() {
        Member m1 = Member.builder().id(1L).name("Carlos").role("gerente").projects(new HashSet<>()).build();
        Member m2 = Member.builder().id(2L).name("Ana").role("funcionário").projects(new HashSet<>()).build();
        when(memberRepository.findAll()).thenReturn(List.of(m1, m2));
        when(memberMapper.toDTO(m1)).thenReturn(new MemberDTO(1L, null, "Carlos", "gerente"));
        when(memberMapper.toDTO(m2)).thenReturn(new MemberDTO(2L, null, "Ana", "funcionário"));

        List<MemberDTO> result = memberService.getAllMembers();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Buscar membro por ID inexistente deve lançar exceção")
    void getMemberById_notFound() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.getMemberById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Buscar membro por ID existente")
    void getMemberById_found() {
        Member member = Member.builder().id(1L).name("Carlos").role("gerente").projects(new HashSet<>()).build();
        MemberDTO dto = new MemberDTO(1L, null, "Carlos", "gerente");
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(memberMapper.toDTO(member)).thenReturn(dto);

        MemberDTO result = memberService.getMemberById(1L);

        assertThat(result.name()).isEqualTo("Carlos");
    }

    @Test
    @DisplayName("findMemberById retorna entidade Member")
    void findMemberById_returnsEntity() {
        Member member = Member.builder().id(1L).name("Carlos").role("gerente").projects(new HashSet<>()).build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        Member result = memberService.findMemberById(1L);

        assertThat(result).isEqualTo(member);
    }

    @Test
    @DisplayName("findMemberByExternalId retorna entidade Member")
    void findMemberByExternalId_found() {
        Member member = Member.builder().id(1L).externalId("ext-001").name("Carlos").role("gerente").projects(new HashSet<>()).build();
        when(memberRepository.findByExternalId("ext-001")).thenReturn(Optional.of(member));

        Member result = memberService.findMemberByExternalId("ext-001");

        assertThat(result.getExternalId()).isEqualTo("ext-001");
    }

    @Test
    @DisplayName("findMemberByExternalId inexistente lança exceção")
    void findMemberByExternalId_notFound() {
        when(memberRepository.findByExternalId("ext-999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.findMemberByExternalId("ext-999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ext-999");
    }

    @Test
    @DisplayName("isFuncionario retorna true para variações de 'funcionário'")
    void isFuncionario_variations() {
        Member comAcento = Member.builder().id(1L).role("funcionário").projects(new HashSet<>()).build();
        Member semAcento = Member.builder().id(2L).role("funcionario").projects(new HashSet<>()).build();
        Member maiusculo = Member.builder().id(3L).role("FUNCIONÁRIO").projects(new HashSet<>()).build();
        Member gerente = Member.builder().id(4L).role("gerente").projects(new HashSet<>()).build();

        assertThat(comAcento.isFuncionario()).isTrue();
        assertThat(semAcento.isFuncionario()).isTrue();
        assertThat(maiusculo.isFuncionario()).isTrue();
        assertThat(gerente.isFuncionario()).isFalse();
    }

    @Test
    @DisplayName("Listar membros com lista vazia retorna lista vazia")
    void getAllMembers_empty() {
        when(memberRepository.findAll()).thenReturn(List.of());

        List<MemberDTO> result = memberService.getAllMembers();

        assertThat(result).isEmpty();
    }
}
