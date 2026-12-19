package br.com.financecontrol.cartao.entity;

import br.com.financecontrol.conta.entity.Conta;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cartoes_credito")
public class CartaoCredito {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String nome;
    @Column(nullable = false, length = 80) private String banco;
    @Column(length = 40) private String bandeira;
    @Column(name = "ultimos_quatro_digitos", length = 4) private String ultimosQuatroDigitos;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal limite;
    @Column(name = "dia_fechamento", nullable = false) private Integer diaFechamento;
    @Column(name = "dia_vencimento", nullable = false) private Integer diaVencimento;
    @Column(nullable = false) private Boolean ativo = true;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_pagamento_id", nullable = false)
    private Conta contaPagamento;

    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getNome(){return nome;} public void setNome(String v){nome=v;}
    public String getBanco(){return banco;} public void setBanco(String v){banco=v;}
    public String getBandeira(){return bandeira;} public void setBandeira(String v){bandeira=v;}
    public String getUltimosQuatroDigitos(){return ultimosQuatroDigitos;} public void setUltimosQuatroDigitos(String v){ultimosQuatroDigitos=v;}
    public BigDecimal getLimite(){return limite;} public void setLimite(BigDecimal v){limite=v;}
    public Integer getDiaFechamento(){return diaFechamento;} public void setDiaFechamento(Integer v){diaFechamento=v;}
    public Integer getDiaVencimento(){return diaVencimento;} public void setDiaVencimento(Integer v){diaVencimento=v;}
    public Boolean getAtivo(){return ativo;} public void setAtivo(Boolean v){ativo=v;}
    public Conta getContaPagamento(){return contaPagamento;} public void setContaPagamento(Conta v){contaPagamento=v;}
}
