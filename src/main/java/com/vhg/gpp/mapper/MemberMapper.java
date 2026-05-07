package com.vhg.gpp.mapper;

import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.dto.member.MemberDTO;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {

    public MemberDTO toDTO(Member member) {
        if (member == null) return null;
        return new MemberDTO(
                member.getId(),
                member.getExternalId(),
                member.getName(),
                member.getRole()
        );
    }
}
