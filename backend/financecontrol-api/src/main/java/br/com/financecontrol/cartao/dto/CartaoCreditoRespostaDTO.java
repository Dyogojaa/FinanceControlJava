
package br.com.financecontrol.cartao.dto;

import java.math.BigDecimal;

public class CartaoCreditoRespostaDTO {

 private Long id;
 private String nome;
 private String banco;
 private String bandeira;
 private String ultimosQuatroDigitos;

 private BigDecimal limite;
 private BigDecimal limiteUtilizado;
 private BigDecimal limiteDisponivel;

 private Integer diaFechamento;
 private Integer diaVencimento;
 private Boolean ativo;
 private Long contaPagamentoId;

 public CartaoCreditoRespostaDTO(
         Long id,
         String nome,
         String banco,
         String bandeira,
         String ultimosQuatroDigitos,
         BigDecimal limite,
         BigDecimal limiteUtilizado,
         BigDecimal limiteDisponivel,
         Integer diaFechamento,
         Integer diaVencimento,
         Boolean ativo,
         Long contaPagamentoId) {

  this.id = id;
  this.nome = nome;
  this.banco = banco;
  this.bandeira = bandeira;
  this.ultimosQuatroDigitos = ultimosQuatroDigitos;
  this.limite = limite;
  this.limiteUtilizado = limiteUtilizado;
  this.limiteDisponivel = limiteDisponivel;
  this.diaFechamento = diaFechamento;
  this.diaVencimento = diaVencimento;
  this.ativo = ativo;
  this.contaPagamentoId = contaPagamentoId;
 }

 public Long getId() {
  return id;
 }

 public String getNome() {
  return nome;
 }

 public String getBanco() {
  return banco;
 }

 public String getBandeira() {
  return bandeira;
 }

 public String getUltimosQuatroDigitos() {
  return ultimosQuatroDigitos;
 }

 public BigDecimal getLimite() {
  return limite;
 }

 public BigDecimal getLimiteUtilizado() {
  return limiteUtilizado;
 }

 public BigDecimal getLimiteDisponivel() {
  return limiteDisponivel;
 }

 public Integer getDiaFechamento() {
  return diaFechamento;
 }

 public Integer getDiaVencimento() {
  return diaVencimento;
 }

 public Boolean getAtivo() {
  return ativo;
 }

 public Long getContaPagamentoId() {
  return contaPagamentoId;
 }
}
