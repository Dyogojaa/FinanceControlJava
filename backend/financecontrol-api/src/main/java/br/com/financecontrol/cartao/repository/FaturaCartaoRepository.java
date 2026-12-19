package br.com.financecontrol.cartao.repository;

import br.com.financecontrol.cartao.entity.FaturaCartao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FaturaCartaoRepository extends JpaRepository<FaturaCartao, Long> {

    Optional<FaturaCartao> findByCartaoIdAndMesReferencia(Long cartaoId, LocalDate mesReferencia);

    List<FaturaCartao> findByCartaoIdOrderByMesReferenciaDesc(Long cartaoId);

    Optional<FaturaCartao> findByIdAndCartao_ContaPagamento_Usuario_Id(Long id, Long usuarioId);
}
