package com.vhg.gpp.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectStatusTest {

    @ParameterizedTest(name = "{0} -> {1} deve ser {2}")
    @CsvSource({
        "EM_ANALISE, ANALISE_REALIZADA, true",
        "ANALISE_REALIZADA, ANALISE_APROVADA, true",
        "ANALISE_APROVADA, INICIADO, true",
        "INICIADO, PLANEJADO, true",
        "PLANEJADO, EM_ANDAMENTO, true",
        "EM_ANDAMENTO, ENCERRADO, true",
        "EM_ANALISE, INICIADO, false",
        "EM_ANALISE, ENCERRADO, false",
        "ENCERRADO, EM_ANALISE, false",
        "PLANEJADO, ANALISE_REALIZADA, false",
    })
    @DisplayName("Transições de status sequenciais")
    void testSequentialTransitions(ProjectStatus from, ProjectStatus to, boolean expected) {
        assertThat(from.canTransitionTo(to)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Qualquer status pode ir para CANCELADO, exceto o próprio CANCELADO")
    void testCancelTransition() {
        for (ProjectStatus status : ProjectStatus.values()) {
            if (status != ProjectStatus.CANCELADO) {
                assertThat(status.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
            }
        }
        assertThat(ProjectStatus.CANCELADO.canTransitionTo(ProjectStatus.CANCELADO)).isFalse();
    }

    @Test
    @DisplayName("CANCELADO não pode transicionar para nenhum outro status")
    void testCancelledCannotTransition() {
        for (ProjectStatus status : ProjectStatus.values()) {
            if (status != ProjectStatus.CANCELADO) {
                assertThat(ProjectStatus.CANCELADO.canTransitionTo(status)).isFalse();
            }
        }
    }

    @Test
    @DisplayName("isDeletionForbidden retorna true para INICIADO, EM_ANDAMENTO e ENCERRADO")
    void testDeletionForbidden() {
        assertThat(ProjectStatus.INICIADO.isDeletionForbidden()).isTrue();
        assertThat(ProjectStatus.EM_ANDAMENTO.isDeletionForbidden()).isTrue();
        assertThat(ProjectStatus.ENCERRADO.isDeletionForbidden()).isTrue();
    }

    @Test
    @DisplayName("isDeletionForbidden retorna false para outros status")
    void testDeletionAllowed() {
        assertThat(ProjectStatus.EM_ANALISE.isDeletionForbidden()).isFalse();
        assertThat(ProjectStatus.ANALISE_REALIZADA.isDeletionForbidden()).isFalse();
        assertThat(ProjectStatus.ANALISE_APROVADA.isDeletionForbidden()).isFalse();
        assertThat(ProjectStatus.PLANEJADO.isDeletionForbidden()).isFalse();
        assertThat(ProjectStatus.CANCELADO.isDeletionForbidden()).isFalse();
    }
}
