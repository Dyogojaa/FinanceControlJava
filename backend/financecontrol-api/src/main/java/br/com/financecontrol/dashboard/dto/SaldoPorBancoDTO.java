
package br.com.financecontrol.dashboard.dto;

import java.math.BigDecimal;

public class SaldoPorBancoDTO {

    private String banco;
    private BigDecimal saldo;

    public SaldoPorBancoDTO(String banco, BigDecimal saldo) {
        this.banco = banco;
        this.saldo = saldo;
    }

    public String getBanco() {
        return banco;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}
