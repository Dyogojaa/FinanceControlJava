
package br.com.financecontrol.conta.repository;

import br.com.financecontrol.conta.entity.Conta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    List<Conta> findByAtivaTrue();

    List<Conta> findByUsuario_Id(Long usuarioId);

    List<Conta> findByUsuario_IdAndAtivaTrue(Long usuarioId);

    Optional<Conta> findByIdAndUsuario_Id(Long id, Long usuarioId);
}
