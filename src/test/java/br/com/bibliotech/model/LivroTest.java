package br.com.bibliotech.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Teste de unidade - Livro")
class LivroTest {

    @Test
    @DisplayName("Novo livro começa com todos os exemplares disponíveis")
    void novoLivroComTodosExemplaresDisponiveis() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 3);

        assertThat(livro.getExemplaresDisponiveis()).isEqualTo(3);
        assertThat(livro.isDisponivel()).isTrue();
    }

    @Test
    @DisplayName("Emprestar um exemplar reduz a quantidade disponível")
    void emprestarReduzDisponiveis() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 2);

        livro.emprestarExemplar();

        assertThat(livro.getExemplaresDisponiveis()).isEqualTo(1);
    }

    @Test
    @DisplayName("Não permite emprestar quando não há exemplares disponíveis")
    void naoEmprestaSemExemplar() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 1);
        livro.emprestarExemplar();

        assertThat(livro.isDisponivel()).isFalse();
        assertThatThrownBy(livro::emprestarExemplar).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Devolver um exemplar aumenta a quantidade disponível")
    void devolverAumentaDisponiveis() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 2);
        livro.emprestarExemplar();

        livro.devolverExemplar();

        assertThat(livro.getExemplaresDisponiveis()).isEqualTo(2);
    }

    @Test
    @DisplayName("Não permite devolver quando todos os exemplares já estão disponíveis")
    void naoDevolveAlemDoTotal() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 2);

        assertThatThrownBy(livro::devolverExemplar).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Atualizar o total mantém os exemplares emprestados")
    void atualizarMantemEmprestados() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 3);
        livro.emprestarExemplar();

        livro.atualizarDados("Dom Casmurro (ed. revista)", "Machado de Assis", 5);

        assertThat(livro.getTotalExemplares()).isEqualTo(5);
        assertThat(livro.getExemplaresDisponiveis()).isEqualTo(4);
        assertThat(livro.getTitulo()).isEqualTo("Dom Casmurro (ed. revista)");
    }

    @Test
    @DisplayName("Não permite total de exemplares menor que os emprestados")
    void naoAtualizaTotalAbaixoDosEmprestados() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", "111", 2);
        livro.emprestarExemplar();
        livro.emprestarExemplar();

        assertThatThrownBy(() -> livro.atualizarDados("Dom Casmurro", "Machado de Assis", 1))
                .isInstanceOf(IllegalStateException.class);
    }
}
