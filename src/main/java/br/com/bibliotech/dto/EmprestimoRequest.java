package br.com.bibliotech.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(
        @NotNull Long usuarioId,
        @NotNull Long livroId) {
}
