
package br.com.financecontrol.transferencia.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransferenciaCadastroDTO {

    @NotBlank(message = "A descrição é obrigatória.")
    @Size(max = 150)
    private String descricao;

    @NotNull(message = "O valor é obrigatório.")
    @DecimalMin(value = "0.01",
            message = "O valor deve ser maior que zero.")
    private BigDecimal valor;

    @NotNull(message = "A data é obrigatória.")
    private LocalDate data;

    @NotNull(message = "A conta de origem é obrigatória.")
    private Long contaOrigemId;

    @NotNull(message = "A conta de destino é obrigatória.")
    private Long contaDestinoId;

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Long getContaOrigemId() {
        return contaOrigemId;
    }

    public void setContaOrigemId(Long contaOrigemId) {
        this.contaOrigemId = contaOrigemId;
    }

    public Long getContaDestinoId() {
        return contaDestinoId;
    }

    public void setContaDestinoId(Long contaDestinoId) {
        this.contaDestinoId = contaDestinoId;
    }
}
