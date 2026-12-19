package br.com.financecontrol.investimento.dto;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.investimento.entity.TipoIndexador;
import br.com.financecontrol.investimento.entity.TipoInvestimento;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InvestimentoCadastroDTO {

    @NotBlank(message = "O nome do investimento é obrigatório.")
    @Size(max = 150)
    private String nome;

    @NotBlank(message = "A instituição é obrigatória.")
    @Size(max = 100)
    private String nomeInstituicao;

    @NotNull(message = "O tipo de investimento é obrigatório.")
    private TipoInvestimento tipoInvestimento;

    @NotNull(message = "O indexador é obrigatório.")
    private TipoIndexador indexador;

    @NotNull(message = "A taxa é obrigatória.")
    @DecimalMin(value = "0.00")
    private BigDecimal taxaPercentual;

    @NotNull(message = "O valor aplicado é obrigatório.")
    @DecimalMin(value = "0.01", message = "O valor aplicado deve ser maior que zero.")
    private BigDecimal valorAplicado;

    private Moeda moeda = Moeda.BRL;

    @NotNull(message = "A data da aplicação é obrigatória.")
    @PastOrPresent(message = "A data da aplicação não pode ser futura.")
    private LocalDate dataAplicacao;

    private LocalDate dataVencimento;

    @NotNull(message = "Informe se possui liquidez diária.")
    private Boolean liquidezDiaria;

    @NotNull(message = "A conta de origem é obrigatória.")
    private Long contaOrigemId;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getNomeInstituicao() { return nomeInstituicao; }
    public void setNomeInstituicao(String nomeInstituicao) { this.nomeInstituicao = nomeInstituicao; }

    public TipoInvestimento getTipoInvestimento() { return tipoInvestimento; }
    public void setTipoInvestimento(TipoInvestimento tipoInvestimento) { this.tipoInvestimento = tipoInvestimento; }

    public TipoIndexador getIndexador() { return indexador; }
    public void setIndexador(TipoIndexador indexador) { this.indexador = indexador; }

    public BigDecimal getTaxaPercentual() { return taxaPercentual; }
    public void setTaxaPercentual(BigDecimal taxaPercentual) { this.taxaPercentual = taxaPercentual; }

    public BigDecimal getValorAplicado() { return valorAplicado; }
    public void setValorAplicado(BigDecimal valorAplicado) { this.valorAplicado = valorAplicado; }

    public Moeda getMoeda() { return moeda; }
    public void setMoeda(Moeda moeda) { this.moeda = moeda; }

    public LocalDate getDataAplicacao() { return dataAplicacao; }
    public void setDataAplicacao(LocalDate dataAplicacao) { this.dataAplicacao = dataAplicacao; }

    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }

    public Boolean getLiquidezDiaria() { return liquidezDiaria; }
    public void setLiquidezDiaria(Boolean liquidezDiaria) { this.liquidezDiaria = liquidezDiaria; }

    public Long getContaOrigemId() { return contaOrigemId; }
    public void setContaOrigemId(Long contaOrigemId) { this.contaOrigemId = contaOrigemId; }
}
