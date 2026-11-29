package br.com.bibliotech.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LivroRequest(
        @NotBlank String titulo,
        @NotBlank String autor,
        @NotBlank String isbn,
        @Min(1) int totalExemplares) {
}
