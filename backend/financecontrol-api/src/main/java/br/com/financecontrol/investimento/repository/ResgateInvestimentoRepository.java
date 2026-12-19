package br.com.financecontrol.investimento.repository;

import br.com.financecontrol.investimento.entity.ResgateInvestimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ResgateInvestimentoRepository
        extends JpaRepository<ResgateInvestimento, Long> {

    @Query("""
        SELECT r
        FROM ResgateInvestimento r
        WHERE r.investimento.id = :investimentoId
          AND r.investimento.contaOrigem.usuario.id = :usuarioId
        ORDER BY r.dataResgate DESC
        """)
    List<ResgateInvestimento> listarPorInvestimentoEUsuario(
            @Param("investimentoId") Long investimentoId,
            @Param("usuarioId") Long usuarioId);

    @Query("""
        SELECT COALESCE(SUM(r.valor), 0)
        FROM ResgateInvestimento r
        WHERE r.investimento.id = :investimentoId
          AND r.investimento.contaOrigem.usuario.id = :usuarioId
        """)
    BigDecimal somarResgatesPorInvestimento(
            @Param("investimentoId") Long investimentoId,
            @Param("usuarioId") Long usuarioId);

    @Query("""
        SELECT COALESCE(SUM(r.valor), 0)
        FROM ResgateInvestimento r
        WHERE r.investimento.contaOrigem.usuario.id = :usuarioId
        """)
    BigDecimal somarResgatesPorUsuario(
            @Param("usuarioId") Long usuarioId);

    @Query("""
        SELECT COALESCE(SUM(r.valor), 0)
        FROM ResgateInvestimento r
        """)
    BigDecimal somarTodosOsResgates();
}
