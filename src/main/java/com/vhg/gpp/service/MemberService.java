package com.vhg.gpp.service;

import com.vhg.gpp.client.MemberApiClient;
import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.dto.member.CreateMemberRequest;
import com.vhg.gpp.dto.member.ExternalMemberDTO;
import com.vhg.gpp.dto.member.MemberDTO;
import com.vhg.gpp.exception.ResourceNotFoundException;
import com.vhg.gpp.mapper.MemberMapper;
import com.vhg.gpp.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberApiClient memberApiClient;
    private final MemberMapper memberMapper;

    @Transactional
    public MemberDTO createMember(CreateMemberRequest request) {
        ExternalMemberDTO external = memberApiClient.createMember(request);

        Member member = Member.builder()
                .externalId(external.id())
                .name(external.name())
                .role(external.role())
                .build();

        Member saved = memberRepository.save(member);
        log.info("Membro criado com id interno: {}", saved.getId());
        return memberMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<MemberDTO> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(memberMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberDTO getMemberById(Long id) {
        Member member = findMemberById(id);
        return memberMapper.toDTO(member);
    }

    @Transactional(readOnly = true)
    public Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membro", id));
    }

    @Transactional(readOnly = true)
    public Member findMemberByExternalId(String externalId) {
        return memberRepository.findByExternalId(externalId)
                .orElseThrow(() -> new ResourceNotFoundException("Membro não encontrado com externalId: " + externalId));
    }
}
