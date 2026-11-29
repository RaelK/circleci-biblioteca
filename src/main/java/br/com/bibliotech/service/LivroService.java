package br.com.bibliotech.service;

import br.com.bibliotech.dto.LivroRequest;
import br.com.bibliotech.exception.RecursoNaoEncontradoException;
import br.com.bibliotech.exception.RegraNegocioException;
import br.com.bibliotech.model.Livro;
import br.com.bibliotech.repository.EmprestimoRepository;
import br.com.bibliotech.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(LivroRepository livroRepository, EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Livro> listar() {
        return livroRepository.findAll();
    }

    public Livro buscarPorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", id));
    }

    @Transactional
    public Livro cadastrar(LivroRequest request) {
        if (livroRepository.existsByIsbn(request.isbn())) {
            throw new RegraNegocioException("Já existe um livro com o ISBN " + request.isbn());
        }
        Livro livro = new Livro(request.titulo(), request.autor(), request.isbn(), request.totalExemplares());
        return livroRepository.save(livro);
    }

    @Transactional
    public Livro atualizar(Long id, LivroRequest request) {
        Livro livro = buscarPorId(id);
        livro.atualizarDados(request.titulo(), request.autor(), request.totalExemplares());
        return livroRepository.save(livro);
    }

    @Transactional
    public void remover(Long id) {
        Livro livro = buscarPorId(id);
        if (emprestimoRepository.existsByLivroIdAndDataDevolucaoIsNull(id)) {
            throw new RegraNegocioException("O livro possui empréstimos ativos e não pode ser removido");
        }
        livroRepository.delete(livro);
    }
}
