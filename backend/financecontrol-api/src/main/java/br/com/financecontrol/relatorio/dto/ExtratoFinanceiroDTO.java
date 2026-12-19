package br.com.financecontrol.relatorio.dto;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.transacao.entity.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ExtratoFinanceiroDTO(
        LocalDate dataInicio,
        LocalDate dataFim,
        List<TotalPorMoeda> totaisPorMoeda,
        List<Lancamento> lancamentos
) {
    public record TotalPorMoeda(
            Moeda moeda,
            BigDecimal receitas,
            BigDecimal despesas,
            BigDecimal resultado
    ) {}

    public record Lancamento(
            Long id,
            String descricao,
            LocalDate data,
            TipoTransacao tipoTransacao,
            BigDecimal valor,
            Moeda moeda,
            Long contaId,
            String nomeConta,
            String nomeBanco,
            Long categoriaId,
            String nomeCategoria
    ) {}
}
