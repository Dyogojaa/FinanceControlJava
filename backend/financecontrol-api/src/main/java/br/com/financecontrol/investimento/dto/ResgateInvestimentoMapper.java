
package br.com.financecontrol.investimento.dto;

import br.com.financecontrol.investimento.entity.ResgateInvestimento;

public class ResgateInvestimentoMapper {

    public static ResgateRespostaDTO paraResposta(
            ResgateInvestimento resgate) {

        return new ResgateRespostaDTO(
                resgate.getId(),
                resgate.getInvestimento().getId(),
                resgate.getInvestimento().getNome(),
                resgate.getContaDestino().getId(),
                resgate.getContaDestino().getNome(),
                resgate.getValor(),
                resgate.getDataResgate(),
                resgate.getDescricao()
        );
    }
}
