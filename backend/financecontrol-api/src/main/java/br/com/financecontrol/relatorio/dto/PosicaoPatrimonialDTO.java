package br.com.financecontrol.relatorio.dto;

import br.com.financecontrol.comum.enums.Moeda;

import java.math.BigDecimal;
import java.util.List;

public record PosicaoPatrimonialDTO(
        List<PosicaoMoeda> posicoesPorMoeda
) {
    public record PosicaoMoeda(
            Moeda moeda,
            BigDecimal saldoContas,
            BigDecimal investimentosLiquidos,
            BigDecimal patrimonioTotal
    ) {}
}
