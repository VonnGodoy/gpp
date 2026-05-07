package com.vhg.gpp.exception;

import com.vhg.gpp.domain.enums.ProjectStatus;

public class InvalidStatusTransitionException extends BusinessException {

    public InvalidStatusTransitionException(ProjectStatus from, ProjectStatus to) {
        super("Transição de status inválida: " + from + " → " + to +
              ". A sequência de status deve ser respeitada.");
    }
}
