package br.com.financecontrol.investimento.dto;

import br.com.financecontrol.investimento.entity.Investimento;

public class InvestimentoMapper {

    public static InvestimentoRespostaDTO paraResposta(Investimento investimento) {

        return new InvestimentoRespostaDTO(
                investimento.getId(),
                investimento.getNome(),
                investimento.getNomeInstituicao(),
                investimento.getTipoInvestimento(),
                investimento.getIndexador(),
                investimento.getTaxaPercentual(),
                investimento.getValorAplicado(),
                investimento.getMoeda(),
                investimento.getDataAplicacao(),
                investimento.getDataVencimento(),
                investimento.getLiquidezDiaria(),
                investimento.getContaOrigem().getId(),
                investimento.getContaOrigem().getNome()
        );
    }
}
