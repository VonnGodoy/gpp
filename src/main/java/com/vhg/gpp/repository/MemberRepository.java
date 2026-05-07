package com.vhg.gpp.repository;

import com.vhg.gpp.domain.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    @Query("""
            SELECT COUNT(DISTINCT p.id) FROM Project p
            JOIN p.members m
            WHERE m.id = :memberId
            AND p.status NOT IN (
                com.vhg.gpp.domain.enums.ProjectStatus.ENCERRADO,
                com.vhg.gpp.domain.enums.ProjectStatus.CANCELADO
            )
            """)
    long countActiveProjectsByMemberId(@Param("memberId") Long memberId);
}
