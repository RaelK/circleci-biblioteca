package br.com.bibliotech.service;

import br.com.bibliotech.dto.LivroRequest;
import br.com.bibliotech.exception.RecursoNaoEncontradoException;
import br.com.bibliotech.exception.RegraNegocioException;
import br.com.bibliotech.model.Livro;
import br.com.bibliotech.repository.EmprestimoRepository;
import br.com.bibliotech.repository.LivroRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Teste de unidade - LivroService")
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;
    @Mock
    private EmprestimoRepository emprestimoRepository;
    @InjectMocks
    private LivroService service;

    @Test
    @DisplayName("Cadastra livro novo com todos os exemplares disponíveis")
    void cadastraLivro() {
        when(livroRepository.existsByIsbn("444")).thenReturn(false);
        when(livroRepository.save(any(Livro.class))).thenAnswer(inv -> inv.getArgument(0));

        Livro livro = service.cadastrar(new LivroRequest("Iracema", "José de Alencar", "444", 2));

        assertThat(livro.getExemplaresDisponiveis()).isEqualTo(2);
    }

    @Test
    @DisplayName("Não cadastra livro com ISBN repetido")
    void naoCadastraIsbnRepetido() {
        when(livroRepository.existsByIsbn("444")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(new LivroRequest("Iracema", "José de Alencar", "444", 2)))
                .isInstanceOf(RegraNegocioException.class);
        verify(livroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lança exceção ao buscar livro inexistente")
    void buscaInexistente() {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    @DisplayName("Não remove livro com empréstimo ativo")
    void naoRemoveComEmprestimoAtivo() {
        Livro livro = new Livro("Iracema", "José de Alencar", "444", 2);
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByLivroIdAndDataDevolucaoIsNull(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.remover(1L)).isInstanceOf(RegraNegocioException.class);
        verify(livroRepository, never()).delete(any());
    }
}
