package br.com.bibliotech.repository;

import br.com.bibliotech.model.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    long countByUsuarioIdAndDataDevolucaoIsNull(Long usuarioId);

    boolean existsByLivroIdAndDataDevolucaoIsNull(Long livroId);

    boolean existsByUsuarioIdAndDataDevolucaoIsNull(Long usuarioId);

    List<Emprestimo> findByUsuarioId(Long usuarioId);

    List<Emprestimo> findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(LocalDate data);
}
