package br.com.financecontrol.investimento.dto;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.investimento.entity.TipoIndexador;
import br.com.financecontrol.investimento.entity.TipoInvestimento;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InvestimentoRespostaDTO {

    private Long id;
    private String nome;
    private String nomeInstituicao;
    private TipoInvestimento tipoInvestimento;
    private TipoIndexador indexador;
    private BigDecimal taxaPercentual;
    private BigDecimal valorAplicado;
    private Moeda moeda;
    private LocalDate dataAplicacao;
    private LocalDate dataVencimento;
    private Boolean liquidezDiaria;
    private Long contaOrigemId;
    private String nomeContaOrigem;

    public InvestimentoRespostaDTO(
            Long id,
            String nome,
            String nomeInstituicao,
            TipoInvestimento tipoInvestimento,
            TipoIndexador indexador,
            BigDecimal taxaPercentual,
            BigDecimal valorAplicado,
            Moeda moeda,
            LocalDate dataAplicacao,
            LocalDate dataVencimento,
            Boolean liquidezDiaria,
            Long contaOrigemId,
            String nomeContaOrigem) {

        this.id = id;
        this.nome = nome;
        this.nomeInstituicao = nomeInstituicao;
        this.tipoInvestimento = tipoInvestimento;
        this.indexador = indexador;
        this.taxaPercentual = taxaPercentual;
        this.valorAplicado = valorAplicado;
        this.moeda = moeda;
        this.dataAplicacao = dataAplicacao;
        this.dataVencimento = dataVencimento;
        this.liquidezDiaria = liquidezDiaria;
        this.contaOrigemId = contaOrigemId;
        this.nomeContaOrigem = nomeContaOrigem;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getNomeInstituicao() { return nomeInstituicao; }
    public TipoInvestimento getTipoInvestimento() { return tipoInvestimento; }
    public TipoIndexador getIndexador() { return indexador; }
    public BigDecimal getTaxaPercentual() { return taxaPercentual; }
    public BigDecimal getValorAplicado() { return valorAplicado; }
    public Moeda getMoeda() { return moeda; }
    public LocalDate getDataAplicacao() { return dataAplicacao; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public Boolean getLiquidezDiaria() { return liquidezDiaria; }
    public Long getContaOrigemId() { return contaOrigemId; }
    public String getNomeContaOrigem() { return nomeContaOrigem; }
}
