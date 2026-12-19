
package br.com.financecontrol.categoria.repository;

import br.com.financecontrol.categoria.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByAtivaTrue();

    List<Categoria> findByUsuario_Id(Long usuarioId);

    List<Categoria> findByUsuario_IdAndAtivaTrue(Long usuarioId);

    Optional<Categoria> findByIdAndUsuario_Id(Long id, Long usuarioId);
}
