
package br.com.financecontrol.investimento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RentabilidadeInvestimentoDTO {

    private Long investimentoId;
    private String nomeInvestimento;
    private BigDecimal valorAplicado;
    private BigDecimal taxaPercentual;
    private String indexador;
    private LocalDate dataAplicacao;
    private LocalDate dataReferencia;

    public RentabilidadeInvestimentoDTO(
            Long investimentoId,
            String nomeInvestimento,
            BigDecimal valorAplicado,
            BigDecimal taxaPercentual,
            String indexador,
            LocalDate dataAplicacao,
            LocalDate dataReferencia) {

        this.investimentoId = investimentoId;
        this.nomeInvestimento = nomeInvestimento;
        this.valorAplicado = valorAplicado;
        this.taxaPercentual = taxaPercentual;
        this.indexador = indexador;
        this.dataAplicacao = dataAplicacao;
        this.dataReferencia = dataReferencia;
    }

    public Long getInvestimentoId() { return investimentoId; }
    public String getNomeInvestimento() { return nomeInvestimento; }
    public BigDecimal getValorAplicado() { return valorAplicado; }
    public BigDecimal getTaxaPercentual() { return taxaPercentual; }
    public String getIndexador() { return indexador; }
    public LocalDate getDataAplicacao() { return dataAplicacao; }
    public LocalDate getDataReferencia() { return dataReferencia; }
}
