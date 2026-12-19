
package br.com.financecontrol.transferencia.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransferenciaRespostaDTO {

    private Long id;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;

    private Long contaOrigemId;
    private String nomeContaOrigem;

    private Long contaDestinoId;
    private String nomeContaDestino;

    public TransferenciaRespostaDTO(
            Long id,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Long contaOrigemId,
            String nomeContaOrigem,
            Long contaDestinoId,
            String nomeContaDestino) {

        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.contaOrigemId = contaOrigemId;
        this.nomeContaOrigem = nomeContaOrigem;
        this.contaDestinoId = contaDestinoId;
        this.nomeContaDestino = nomeContaDestino;
    }

    public Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public Long getContaOrigemId() {
        return contaOrigemId;
    }

    public String getNomeContaOrigem() {
        return nomeContaOrigem;
    }

    public Long getContaDestinoId() {
        return contaDestinoId;
    }

    public String getNomeContaDestino() {
        return nomeContaDestino;
    }
}
