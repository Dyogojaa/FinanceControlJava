
package br.com.financecontrol.investimento.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ResgateCadastroDTO {

    @NotNull(message = "O investimento é obrigatório.")
    private Long investimentoId;

    @NotNull(message = "A conta de destino é obrigatória.")
    private Long contaDestinoId;

    @NotNull(message = "O valor do resgate é obrigatório.")
    @DecimalMin(value = "0.01",
            message = "O valor deve ser maior que zero.")
    private BigDecimal valor;

    @NotNull(message = "A data do resgate é obrigatória.")
    @PastOrPresent(message = "A data do resgate não pode ser futura.")
    private LocalDate dataResgate;

    @Size(max = 150)
    private String descricao;

    public Long getInvestimentoId() {
        return investimentoId;
    }

    public void setInvestimentoId(Long investimentoId) {
        this.investimentoId = investimentoId;
    }

    public Long getContaDestinoId() {
        return contaDestinoId;
    }

    public void setContaDestinoId(Long contaDestinoId) {
        this.contaDestinoId = contaDestinoId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getDataResgate() {
        return dataResgate;
    }

    public void setDataResgate(LocalDate dataResgate) {
        this.dataResgate = dataResgate;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
