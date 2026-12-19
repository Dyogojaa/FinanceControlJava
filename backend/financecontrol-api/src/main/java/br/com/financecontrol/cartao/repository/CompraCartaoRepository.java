package br.com.financecontrol.cartao.repository;

import br.com.financecontrol.cartao.entity.CompraCartao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompraCartaoRepository extends JpaRepository<CompraCartao, Long> {

    List<CompraCartao> findByCartaoIdOrderByDataCompraDesc(Long cartaoId);
}
