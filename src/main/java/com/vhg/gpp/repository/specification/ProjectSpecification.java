package com.vhg.gpp.repository.specification;

import com.vhg.gpp.domain.entity.Project;
import com.vhg.gpp.domain.enums.ProjectStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjectSpecification {

    private ProjectSpecification() {}

    public static Specification<Project> withFilters(
            String name,
            ProjectStatus status,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            Long managerId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (startDateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), startDateFrom));
            }
            if (startDateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), startDateTo));
            }
            if (managerId != null) {
                predicates.add(cb.equal(root.get("manager").get("id"), managerId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
