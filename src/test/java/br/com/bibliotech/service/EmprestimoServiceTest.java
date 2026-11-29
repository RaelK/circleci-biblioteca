package br.com.bibliotech.service;

import br.com.bibliotech.exception.RecursoNaoEncontradoException;
import br.com.bibliotech.exception.RegraNegocioException;
import br.com.bibliotech.model.Emprestimo;
import br.com.bibliotech.model.Livro;
import br.com.bibliotech.model.Usuario;
import br.com.bibliotech.repository.EmprestimoRepository;
import br.com.bibliotech.repository.LivroRepository;
import br.com.bibliotech.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Teste de unidade - EmprestimoService")
class EmprestimoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 29);

    @Mock
    private EmprestimoRepository emprestimoRepository;
    @Mock
    private LivroRepository livroRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    private EmprestimoService service;
    private Livro livro;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        Clock relogioFixo = Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC);
        service = new EmprestimoService(emprestimoRepository, livroRepository, usuarioRepository, relogioFixo);
        livro = new Livro("Memórias Póstumas", "Machado de Assis", "333", 1);
        usuario = new Usuario("Ana", "ana@email.com");
    }

    @Test
    @DisplayName("Realiza empréstimo com prazo de 14 dias e baixa o exemplar")
    void realizaEmprestimo() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(2L)).thenReturn(Optional.of(livro));
        when(emprestimoRepository.countByUsuarioIdAndDataDevolucaoIsNull(1L)).thenReturn(0L);
        when(livroRepository.save(any(Livro.class))).thenAnswer(inv -> inv.getArgument(0));
        when(emprestimoRepository.save(any(Emprestimo.class))).thenAnswer(inv -> inv.getArgument(0));

        Emprestimo emprestimo = service.realizarEmprestimo(1L, 2L);

        assertThat(emprestimo.getDataEmprestimo()).isEqualTo(HOJE);
        assertThat(emprestimo.getDataPrevistaDevolucao()).isEqualTo(HOJE.plusDays(EmprestimoService.PRAZO_DIAS));
        assertThat(livro.getExemplaresDisponiveis()).isZero();
    }

    @Test
    @DisplayName("Recusa empréstimo quando o usuário atingiu o limite")
    void recusaAcimaDoLimite() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(2L)).thenReturn(Optional.of(livro));
        when(emprestimoRepository.countByUsuarioIdAndDataDevolucaoIsNull(1L))
                .thenReturn((long) EmprestimoService.LIMITE_EMPRESTIMOS_ATIVOS);

        assertThatThrownBy(() -> service.realizarEmprestimo(1L, 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("limite");
        verify(emprestimoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Recusa empréstimo quando não há exemplar disponível")
    void recusaSemExemplar() {
        livro.emprestarExemplar();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(2L)).thenReturn(Optional.of(livro));
        when(emprestimoRepository.countByUsuarioIdAndDataDevolucaoIsNull(1L)).thenReturn(0L);

        assertThatThrownBy(() -> service.realizarEmprestimo(1L, 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("exemplares");
    }

    @Test
    @DisplayName("Recusa empréstimo para usuário inexistente")
    void recusaUsuarioInexistente() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.realizarEmprestimo(99L, 2L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    @DisplayName("Devolução dentro do prazo não gera multa")
    void devolucaoNoPrazoSemMulta() {
        livro.emprestarExemplar();
        Emprestimo emprestimo = new Emprestimo(livro, usuario, HOJE.minusDays(5), EmprestimoService.PRAZO_DIAS);
        when(emprestimoRepository.findById(7L)).thenReturn(Optional.of(emprestimo));
        when(livroRepository.save(any(Livro.class))).thenAnswer(inv -> inv.getArgument(0));
        when(emprestimoRepository.save(any(Emprestimo.class))).thenAnswer(inv -> inv.getArgument(0));

        Emprestimo devolvido = service.devolver(7L);

        assertThat(devolvido.getDataDevolucao()).isEqualTo(HOJE);
        assertThat(devolvido.getMulta()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(livro.getExemplaresDisponiveis()).isEqualTo(1);
    }

    @Test
    @DisplayName("Devolução com 6 dias de atraso gera multa de R$ 12,00")
    void devolucaoAtrasadaComMulta() {
        livro.emprestarExemplar();
        Emprestimo emprestimo = new Emprestimo(livro, usuario, HOJE.minusDays(20), EmprestimoService.PRAZO_DIAS);
        when(emprestimoRepository.findById(7L)).thenReturn(Optional.of(emprestimo));
        when(livroRepository.save(any(Livro.class))).thenAnswer(inv -> inv.getArgument(0));
        when(emprestimoRepository.save(any(Emprestimo.class))).thenAnswer(inv -> inv.getArgument(0));

        Emprestimo devolvido = service.devolver(7L);

        assertThat(devolvido.getMulta()).isEqualByComparingTo("12.00");
    }

    @Test
    @DisplayName("Não permite devolver um empréstimo já devolvido")
    void naoDevolveDuasVezes() {
        Emprestimo emprestimo = new Emprestimo(livro, usuario, HOJE.minusDays(5), EmprestimoService.PRAZO_DIAS);
        emprestimo.registrarDevolucao(HOJE.minusDays(1), BigDecimal.ZERO);
        when(emprestimoRepository.findById(7L)).thenReturn(Optional.of(emprestimo));

        assertThatThrownBy(() -> service.devolver(7L)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("Multa é R$ 2,00 por dia de atraso e zero no prazo")
    void calculaMulta() {
        Emprestimo emprestimo = new Emprestimo(livro, usuario, LocalDate.of(2026, 11, 1), 14);

        assertThat(service.calcularMulta(emprestimo, LocalDate.of(2026, 11, 15))).isEqualByComparingTo("0");
        assertThat(service.calcularMulta(emprestimo, LocalDate.of(2026, 11, 18))).isEqualByComparingTo("6.00");
    }
}
