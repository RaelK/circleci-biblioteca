package br.com.bibliotech.integration;

import br.com.bibliotech.dto.LivroRequest;
import br.com.bibliotech.dto.UsuarioRequest;
import br.com.bibliotech.exception.RegraNegocioException;
import br.com.bibliotech.model.Emprestimo;
import br.com.bibliotech.model.Livro;
import br.com.bibliotech.model.Usuario;
import br.com.bibliotech.repository.LivroRepository;
import br.com.bibliotech.service.EmprestimoService;
import br.com.bibliotech.service.LivroService;
import br.com.bibliotech.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste de integração: service + repository + banco H2 reais, sem mocks.
 * Cada teste roda numa transação desfeita ao final (@Transactional).
 */
@SpringBootTest
@Transactional
@DisplayName("Teste de integração - fluxo de empréstimo com banco de dados")
class EmprestimoServiceIT {

    @Autowired
    private LivroService livroService;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private EmprestimoService emprestimoService;
    @Autowired
    private LivroRepository livroRepository;

    @Test
    @DisplayName("Empréstimo e devolução atualizam o estoque no banco")
    void fluxoEmprestimoEDevolucao() {
        Livro livro = livroService.cadastrar(new LivroRequest("Vidas Secas", "Graciliano Ramos", "IT-001", 2));
        Usuario usuario = usuarioService.cadastrar(new UsuarioRequest("Bruno", "bruno@it.com"));

        Emprestimo emprestimo = emprestimoService.realizarEmprestimo(usuario.getId(), livro.getId());
        assertThat(emprestimo.getId()).isNotNull();
        assertThat(livroRepository.findById(livro.getId()).orElseThrow().getExemplaresDisponiveis()).isEqualTo(1);
        assertThat(emprestimoService.listarPorUsuario(usuario.getId())).hasSize(1);

        Emprestimo devolvido = emprestimoService.devolver(emprestimo.getId());
        assertThat(devolvido.isAtivo()).isFalse();
        assertThat(devolvido.getMulta()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(livroRepository.findById(livro.getId()).orElseThrow().getExemplaresDisponiveis()).isEqualTo(2);
    }

    @Test
    @DisplayName("Banco respeita o limite de 3 empréstimos ativos por usuário")
    void limiteDeEmprestimos() {
        Usuario usuario = usuarioService.cadastrar(new UsuarioRequest("Carla", "carla@it.com"));
        for (int i = 1; i <= 3; i++) {
            Livro livro = livroService.cadastrar(new LivroRequest("Livro " + i, "Autor", "IT-LIM-" + i, 1));
            emprestimoService.realizarEmprestimo(usuario.getId(), livro.getId());
        }
        Livro quarto = livroService.cadastrar(new LivroRequest("Livro 4", "Autor", "IT-LIM-4", 1));

        assertThatThrownBy(() -> emprestimoService.realizarEmprestimo(usuario.getId(), quarto.getId()))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("Usuário com empréstimo ativo não pode ser removido")
    void naoRemoveUsuarioComEmprestimoAtivo() {
        Livro livro = livroService.cadastrar(new LivroRequest("Capitães da Areia", "Jorge Amado", "IT-002", 1));
        Usuario usuario = usuarioService.cadastrar(new UsuarioRequest("Diego", "diego@it.com"));
        emprestimoService.realizarEmprestimo(usuario.getId(), livro.getId());

        assertThatThrownBy(() -> usuarioService.remover(usuario.getId()))
                .isInstanceOf(RegraNegocioException.class);
    }
}
