package br.com.financecontrol.transferencia.repository;

import br.com.financecontrol.transferencia.entity.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransferenciaRepository
        extends JpaRepository<Transferencia, Long> {

    @Query("""
        SELECT t
        FROM Transferencia t
        WHERE t.contaOrigem.usuario.id = :usuarioId
          AND t.contaDestino.usuario.id = :usuarioId
        ORDER BY t.data DESC, t.id DESC
        """)
    List<Transferencia> listarPorUsuario(
            @Param("usuarioId") Long usuarioId);
}
