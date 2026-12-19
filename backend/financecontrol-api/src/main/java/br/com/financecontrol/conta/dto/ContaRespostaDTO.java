package br.com.financecontrol.conta.dto;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.entity.TipoConta;
import java.math.BigDecimal;

public class ContaRespostaDTO {

    private Long id;
    private String nome;
    private String nomeBanco;
    private TipoConta tipoConta;
    private Moeda moeda;
    private BigDecimal saldo;
    private Boolean ativa;

    public ContaRespostaDTO() {
    }

    public ContaRespostaDTO(
            Long id,
            String nome,
            String nomeBanco,
            TipoConta tipoConta,
            Moeda moeda,
            BigDecimal saldo,
            Boolean ativa) {

        this.id = id;
        this.nome = nome;
        this.nomeBanco = nomeBanco;
        this.tipoConta = tipoConta;
        this.moeda = moeda;
        this.saldo = saldo;
        this.ativa = ativa;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getNomeBanco() { return nomeBanco; }
    public void setNomeBanco(String nomeBanco) { this.nomeBanco = nomeBanco; }

    public TipoConta getTipoConta() { return tipoConta; }
    public void setTipoConta(TipoConta tipoConta) { this.tipoConta = tipoConta; }

    public Moeda getMoeda() { return moeda; }
    public void setMoeda(Moeda moeda) { this.moeda = moeda; }

    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }

    public Boolean getAtiva() { return ativa; }
    public void setAtiva(Boolean ativa) { this.ativa = ativa; }
}
