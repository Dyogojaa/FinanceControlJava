
package br.com.financecontrol.dashboard.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public class EvolucaoMensalDTO {

    private YearMonth mes;
    private BigDecimal receitas;
    private BigDecimal despesas;
    private BigDecimal resultado;

    public EvolucaoMensalDTO(
            YearMonth mes,
            BigDecimal receitas,
            BigDecimal despesas) {
        this.mes = mes;
        this.receitas = receitas;
        this.despesas = despesas;
        this.resultado = receitas.subtract(despesas);
    }

    public YearMonth getMes() { return mes; }
    public BigDecimal getReceitas() { return receitas; }
    public BigDecimal getDespesas() { return despesas; }
    public BigDecimal getResultado() { return resultado; }
}
