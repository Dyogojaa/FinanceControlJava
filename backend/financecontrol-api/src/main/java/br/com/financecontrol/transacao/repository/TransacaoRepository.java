package br.com.financecontrol.transacao.repository;

import br.com.financecontrol.transacao.entity.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByDataBetween(LocalDate inicio, LocalDate fim);

    List<Transacao> findAllByContaUsuarioId(Long usuarioId);

    List<Transacao> findAllByContaUsuarioIdAndDataBetween(
            Long usuarioId, LocalDate inicio, LocalDate fim);

    Optional<Transacao> findByIdAndContaUsuarioId(Long id, Long usuarioId);
}
