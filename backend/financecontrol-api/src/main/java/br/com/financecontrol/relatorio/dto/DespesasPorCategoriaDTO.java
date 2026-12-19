package br.com.financecontrol.relatorio.dto;

import br.com.financecontrol.comum.enums.Moeda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DespesasPorCategoriaDTO(
        LocalDate dataInicio,
        LocalDate dataFim,
        List<CategoriaResumo> categorias
) {
    public record CategoriaResumo(
            Long categoriaId,
            String nomeCategoria,
            Moeda moeda,
            BigDecimal totalDespesas,
            BigDecimal percentual
    ) {}
}
