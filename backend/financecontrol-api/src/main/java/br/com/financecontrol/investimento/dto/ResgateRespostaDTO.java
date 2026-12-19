
package br.com.financecontrol.investimento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ResgateRespostaDTO {

    private Long id;
    private Long investimentoId;
    private String nomeInvestimento;
    private Long contaDestinoId;
    private String nomeContaDestino;
    private BigDecimal valor;
    private LocalDate dataResgate;
    private String descricao;

    public ResgateRespostaDTO(
            Long id,
            Long investimentoId,
            String nomeInvestimento,
            Long contaDestinoId,
            String nomeContaDestino,
            BigDecimal valor,
            LocalDate dataResgate,
            String descricao) {

        this.id = id;
        this.investimentoId = investimentoId;
        this.nomeInvestimento = nomeInvestimento;
        this.contaDestinoId = contaDestinoId;
        this.nomeContaDestino = nomeContaDestino;
        this.valor = valor;
        this.dataResgate = dataResgate;
        this.descricao = descricao;
    }

    public Long getId() { return id; }
    public Long getInvestimentoId() { return investimentoId; }
    public String getNomeInvestimento() { return nomeInvestimento; }
    public Long getContaDestinoId() { return contaDestinoId; }
    public String getNomeContaDestino() { return nomeContaDestino; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getDataResgate() { return dataResgate; }
    public String getDescricao() { return descricao; }
}
