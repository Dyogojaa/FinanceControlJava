package br.com.financecontrol.investimento.entity;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.entity.Conta;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "investimentos")
public class Investimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(name = "nome_instituicao", nullable = false, length = 100)
    private String nomeInstituicao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_investimento", nullable = false, length = 40)
    private TipoInvestimento tipoInvestimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoIndexador indexador;

    @Column(name = "taxa_percentual", nullable = false, precision = 10, scale = 4)
    private BigDecimal taxaPercentual;

    @Column(name = "valor_aplicado", nullable = false, precision = 18, scale = 2)
    private BigDecimal valorAplicado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Moeda moeda = Moeda.BRL;

    @Column(name = "data_aplicacao", nullable = false)
    private LocalDate dataAplicacao;

    @Column(name = "data_vencimento")
    private LocalDate dataVencimento;

    @Column(name = "liquidez_diaria", nullable = false)
    private Boolean liquidezDiaria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_origem_id", nullable = false)
    private Conta contaOrigem;

    public Investimento() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public Conta getContaOrigem() { return contaOrigem; }
    public void setContaOrigem(Conta contaOrigem) { this.contaOrigem = contaOrigem; }
}
