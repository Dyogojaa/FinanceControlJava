package br.com.financecontrol.cartao.entity;

import br.com.financecontrol.conta.entity.Conta;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pagamentos_fatura")
public class PagamentoFatura {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fatura_id", nullable = false) private FaturaCartao fatura;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "conta_id", nullable = false) private Conta conta;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal valor;
    @Column(name = "data_pagamento", nullable = false) private LocalDate dataPagamento;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public FaturaCartao getFatura(){return fatura;} public void setFatura(FaturaCartao v){fatura=v;}
    public Conta getConta(){return conta;} public void setConta(Conta v){conta=v;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal v){valor=v;}
    public LocalDate getDataPagamento(){return dataPagamento;} public void setDataPagamento(LocalDate v){dataPagamento=v;}
}
