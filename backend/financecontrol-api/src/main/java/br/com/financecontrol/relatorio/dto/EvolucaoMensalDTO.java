package br.com.financecontrol.relatorio.dto;

import br.com.financecontrol.comum.enums.Moeda;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record EvolucaoMensalDTO(
        int ano,
        List<MesResumo> meses
) {
    public record MesResumo(
            YearMonth mes,
            Moeda moeda,
            BigDecimal receitas,
            BigDecimal despesas,
            BigDecimal resultado
    ) {}
}
