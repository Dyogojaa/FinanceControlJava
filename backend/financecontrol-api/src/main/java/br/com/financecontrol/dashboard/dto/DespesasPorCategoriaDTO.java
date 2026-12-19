
package br.com.financecontrol.dashboard.dto;

import java.math.BigDecimal;

public class DespesasPorCategoriaDTO {

    private String categoria;
    private BigDecimal valor;

    public DespesasPorCategoriaDTO(String categoria, BigDecimal valor) {
        this.categoria = categoria;
        this.valor = valor;
    }

    public String getCategoria() { return categoria; }
    public BigDecimal getValor() { return valor; }
}
