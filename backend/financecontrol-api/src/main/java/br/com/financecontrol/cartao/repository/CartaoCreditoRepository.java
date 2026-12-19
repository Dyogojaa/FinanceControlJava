package br.com.financecontrol.cartao.repository;

import br.com.financecontrol.cartao.entity.CartaoCredito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartaoCreditoRepository extends JpaRepository<CartaoCredito, Long> {

    List<CartaoCredito> findAllByContaPagamento_Usuario_IdOrderByIdAsc(Long usuarioId);

    Optional<CartaoCredito> findByIdAndContaPagamento_Usuario_Id(Long id, Long usuarioId);
}
