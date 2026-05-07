package com.vhg.gpp.mapper;

import com.vhg.gpp.domain.entity.Member;
import com.vhg.gpp.dto.member.MemberDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class MemberMapperTest {

    private final MemberMapper mapper = new MemberMapper();

    @Test
    @DisplayName("toDTO converte Member para MemberDTO corretamente")
    void toDTO_success() {
        Member member = Member.builder()
                .id(1L).externalId("ext-001").name("Carlos").role("gerente")
                .projects(new HashSet<>()).build();

        MemberDTO dto = mapper.toDTO(member);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.externalId()).isEqualTo("ext-001");
        assertThat(dto.name()).isEqualTo("Carlos");
        assertThat(dto.role()).isEqualTo("gerente");
    }

    @Test
    @DisplayName("toDTO com null retorna null")
    void toDTO_null_returnsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
