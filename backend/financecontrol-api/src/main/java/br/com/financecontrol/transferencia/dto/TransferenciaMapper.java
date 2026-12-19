
package br.com.financecontrol.transferencia.dto;

import br.com.financecontrol.transferencia.entity.Transferencia;

public class TransferenciaMapper {

    public static TransferenciaRespostaDTO paraResposta(
            Transferencia transferencia) {

        return new TransferenciaRespostaDTO(
                transferencia.getId(),
                transferencia.getDescricao(),
                transferencia.getValor(),
                transferencia.getData(),
                transferencia.getContaOrigem().getId(),
                transferencia.getContaOrigem().getNome(),
                transferencia.getContaDestino().getId(),
                transferencia.getContaDestino().getNome()
        );
    }
}
