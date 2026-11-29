package br.com.bibliotech.service;

import br.com.bibliotech.exception.RecursoNaoEncontradoException;
import br.com.bibliotech.exception.RegraNegocioException;
import br.com.bibliotech.model.Emprestimo;
import br.com.bibliotech.model.Livro;
import br.com.bibliotech.model.Usuario;
import br.com.bibliotech.repository.EmprestimoRepository;
import br.com.bibliotech.repository.LivroRepository;
import br.com.bibliotech.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class EmprestimoService {

    public static final int PRAZO_DIAS = 14;
    public static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("2.00");

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             LivroRepository livroRepository,
                             UsuarioRepository usuarioRepository,
                             Clock clock) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.clock = clock;
    }

    @Transactional
    public Emprestimo realizarEmprestimo(Long usuarioId, Long livroId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", livroId));

        if (emprestimoRepository.countByUsuarioIdAndDataDevolucaoIsNull(usuarioId) >= LIMITE_EMPRESTIMOS_ATIVOS) {
            throw new RegraNegocioException("O usuário já atingiu o limite de "
                    + LIMITE_EMPRESTIMOS_ATIVOS + " empréstimos ativos");
        }
        if (!livro.isDisponivel()) {
            throw new RegraNegocioException("Não há exemplares disponíveis do livro " + livro.getTitulo());
        }

        livro.emprestarExemplar();
        livroRepository.save(livro);
        return emprestimoRepository.save(new Emprestimo(livro, usuario, hoje(), PRAZO_DIAS));
    }

    @Transactional
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = buscarPorId(emprestimoId);
        if (!emprestimo.isAtivo()) {
            throw new RegraNegocioException("O empréstimo " + emprestimoId + " já foi devolvido");
        }
        LocalDate hoje = hoje();
        emprestimo.registrarDevolucao(hoje, calcularMulta(emprestimo, hoje));
        emprestimo.getLivro().devolverExemplar();
        livroRepository.save(emprestimo.getLivro());
        return emprestimoRepository.save(emprestimo);
    }

    public BigDecimal calcularMulta(Emprestimo emprestimo, LocalDate dataDevolucao) {
        long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), dataDevolucao);
        if (diasAtraso <= 0) {
            return BigDecimal.ZERO;
        }
        return MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso));
    }

    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo", id));
    }

    public List<Emprestimo> listarPorUsuario(Long usuarioId) {
        return emprestimoRepository.findByUsuarioId(usuarioId);
    }

    public List<Emprestimo> listarAtrasados() {
        return emprestimoRepository.findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(hoje());
    }

    private LocalDate hoje() {
        return LocalDate.now(clock);
    }
}
