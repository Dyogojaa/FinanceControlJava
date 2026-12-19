
package br.com.financecontrol.dashboard.dto;

import java.math.BigDecimal;

public class ResultadoPorBancoDTO {

    private String banco;
    private BigDecimal receitas;
    private BigDecimal despesas;
    private BigDecimal resultado;

    public ResultadoPorBancoDTO(
            String banco,
            BigDecimal receitas,
            BigDecimal despesas) {

        this.banco = banco;
        this.receitas = receitas;
        this.despesas = despesas;
        this.resultado = receitas.subtract(despesas);
    }

    public String getBanco() {
        return banco;
    }

    public BigDecimal getReceitas() {
        return receitas;
    }

    public BigDecimal getDespesas() {
        return despesas;
    }

    public BigDecimal getResultado() {
        return resultado;
    }
}
