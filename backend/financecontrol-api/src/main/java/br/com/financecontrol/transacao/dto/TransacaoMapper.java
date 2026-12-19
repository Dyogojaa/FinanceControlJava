
package br.com.financecontrol.transacao.dto;

import br.com.financecontrol.transacao.entity.Transacao;

public class TransacaoMapper {

    public static TransacaoRespostaDTO paraResposta(Transacao transacao) {
        return new TransacaoRespostaDTO(
                transacao.getId(),
                transacao.getDescricao(),
                transacao.getValor(),
                transacao.getData(),
                transacao.getTipoTransacao(),
                transacao.getConta().getId(),
                transacao.getConta().getNome(),
                transacao.getCategoria().getId(),
                transacao.getCategoria().getNome()
        );
    }
}
