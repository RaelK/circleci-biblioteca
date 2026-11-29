package br.com.bibliotech.service;

import br.com.bibliotech.dto.UsuarioRequest;
import br.com.bibliotech.exception.RecursoNaoEncontradoException;
import br.com.bibliotech.exception.RegraNegocioException;
import br.com.bibliotech.model.Usuario;
import br.com.bibliotech.repository.EmprestimoRepository;
import br.com.bibliotech.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, EmprestimoRepository emprestimoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }

    @Transactional
    public Usuario cadastrar(UsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + request.email());
        }
        return usuarioRepository.save(new Usuario(request.nome(), request.email()));
    }

    @Transactional
    public void remover(Long id) {
        Usuario usuario = buscarPorId(id);
        if (emprestimoRepository.existsByUsuarioIdAndDataDevolucaoIsNull(id)) {
            throw new RegraNegocioException("O usuário possui empréstimos ativos e não pode ser removido");
        }
        usuarioRepository.delete(usuario);
    }
}
