
package br.com.financecontrol.comum.service;

import br.com.financecontrol.comum.dto.CotacaoMoedaRespostaDTO;
import br.com.financecontrol.comum.enums.Moeda;

import java.time.LocalDate;
import java.util.List;

public interface ICotacaoMoedaService {

    CotacaoMoedaRespostaDTO obterUltimaCotacao(Moeda moeda);

    CotacaoMoedaRespostaDTO obterCotacaoPorData(
            Moeda moeda,
            LocalDate data
    );

    List<CotacaoMoedaRespostaDTO> obterHistorico(Moeda moeda);
    CotacaoMoedaRespostaDTO atualizarCotacao(Moeda moeda, LocalDate data);
}
