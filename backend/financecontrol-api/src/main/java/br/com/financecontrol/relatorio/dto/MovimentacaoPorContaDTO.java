package br.com.financecontrol.relatorio.dto;

import br.com.financecontrol.comum.enums.Moeda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MovimentacaoPorContaDTO(
        LocalDate dataInicio,
        LocalDate dataFim,
        List<ContaResumo> contas
) {
    public record ContaResumo(
            Long contaId,
            String nomeConta,
            String nomeBanco,
            Moeda moeda,
            BigDecimal receitas,
            BigDecimal despesas,
            BigDecimal resultado,
            long quantidadeMovimentacoes
    ) {}
}
