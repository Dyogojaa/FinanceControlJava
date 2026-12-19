package br.com.financecontrol.investimento.repository;

import br.com.financecontrol.investimento.entity.Investimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InvestimentoRepository
        extends JpaRepository<Investimento, Long> {

    @Query("""
        SELECT i
        FROM Investimento i
        WHERE i.contaOrigem.usuario.id = :usuarioId
        ORDER BY i.dataAplicacao DESC
        """)
    List<Investimento> listarPorUsuario(
            @Param("usuarioId") Long usuarioId);

    Optional<Investimento> findByIdAndContaOrigem_Usuario_Id(
            Long id, Long usuarioId);
}
