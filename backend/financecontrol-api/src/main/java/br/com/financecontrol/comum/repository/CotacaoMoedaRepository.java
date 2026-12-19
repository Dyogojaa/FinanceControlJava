
package br.com.financecontrol.comum.repository;

import br.com.financecontrol.comum.entity.CotacaoMoeda;
import br.com.financecontrol.comum.enums.Moeda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CotacaoMoedaRepository
        extends JpaRepository<CotacaoMoeda, Long> {

    Optional<CotacaoMoeda> findByMoedaAndDataCotacao(
            Moeda moeda,
            LocalDate dataCotacao
    );

    Optional<CotacaoMoeda> findFirstByMoedaOrderByDataCotacaoDesc(
            Moeda moeda
    );

    List<CotacaoMoeda> findByMoedaOrderByDataCotacaoDesc(
            Moeda moeda
    );

    Optional<CotacaoMoeda> findFirstByMoedaAndDataCotacaoLessThanEqualOrderByDataCotacaoDesc(
            Moeda moeda,
            LocalDate dataCotacao
    );
}
