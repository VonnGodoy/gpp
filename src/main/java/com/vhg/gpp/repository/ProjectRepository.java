package com.vhg.gpp.repository;

import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.domain.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    Page<Project> findByStatus(ProjectStatus status, Pageable pageable);

    @Query("SELECT p.status, COUNT(p) FROM Project p GROUP BY p.status")
    List<Object[]> countByStatus();

    @Query("SELECT p.status, SUM(p.totalBudget) FROM Project p GROUP BY p.status")
    List<Object[]> sumBudgetByStatus();

    @Query("""
            SELECT p FROM Project p
            WHERE p.status = com.vhg.gpp.domain.enums.ProjectStatus.ENCERRADO
            AND p.actualEndDate IS NOT NULL
            """)
    List<Project> findClosedProjectsWithActualEndDate();

    @Query("""
            SELECT COUNT(DISTINCT m.id)
            FROM Project p JOIN p.members m
            """)
    Long countUniqueMembersAllocated();
}
