package com.vhg.gpp.domain.enums;

import java.util.List;

public enum ProjectStatus {
    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    private static final List<ProjectStatus> ORDERED_SEQUENCE = List.of(
            EM_ANALISE,
            ANALISE_REALIZADA,
            ANALISE_APROVADA,
            INICIADO,
            PLANEJADO,
            EM_ANDAMENTO,
            ENCERRADO
    );

    public boolean canTransitionTo(ProjectStatus next) {
        if (next == CANCELADO) {
            return this != CANCELADO;
        }
        if (this == CANCELADO) {
            return false;
        }
        int currentIndex = ORDERED_SEQUENCE.indexOf(this);
        int nextIndex = ORDERED_SEQUENCE.indexOf(next);
        return nextIndex == currentIndex + 1;
    }

    public boolean isDeletionForbidden() {
        return this == INICIADO || this == EM_ANDAMENTO || this == ENCERRADO;
    }
}
