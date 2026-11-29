package br.com.bibliotech.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Teste de unidade - Emprestimo")
class EmprestimoTest {

    private final Livro livro = new Livro("O Cortiço", "Aluísio Azevedo", "222", 1);
    private final Usuario usuario = new Usuario("Ana", "ana@email.com");

    @Test
    @DisplayName("Data prevista de devolução é a data do empréstimo mais o prazo")
    void calculaDataPrevista() {
        Emprestimo emprestimo = new Emprestimo(livro, usuario, LocalDate.of(2026, 11, 1), 14);

        assertThat(emprestimo.getDataPrevistaDevolucao()).isEqualTo(LocalDate.of(2026, 11, 15));
        assertThat(emprestimo.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Empréstimo fica atrasado depois da data prevista")
    void identificaAtraso() {
        Emprestimo emprestimo = new Emprestimo(livro, usuario, LocalDate.of(2026, 11, 1), 14);

        assertThat(emprestimo.isAtrasado(LocalDate.of(2026, 11, 15))).isFalse();
        assertThat(emprestimo.isAtrasado(LocalDate.of(2026, 11, 16))).isTrue();
    }

    @Test
    @DisplayName("Não permite registrar a devolução duas vezes")
    void naoDevolveDuasVezes() {
        Emprestimo emprestimo = new Emprestimo(livro, usuario, LocalDate.of(2026, 11, 1), 14);
        emprestimo.registrarDevolucao(LocalDate.of(2026, 11, 10), BigDecimal.ZERO);

        assertThat(emprestimo.isAtivo()).isFalse();
        assertThatThrownBy(() -> emprestimo.registrarDevolucao(LocalDate.of(2026, 11, 11), BigDecimal.ZERO))
                .isInstanceOf(IllegalStateException.class);
    }
}
