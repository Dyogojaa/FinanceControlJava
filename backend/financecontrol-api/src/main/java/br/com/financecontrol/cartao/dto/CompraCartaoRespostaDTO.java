package br.com.financecontrol.cartao.dto;
import java.math.BigDecimal; import java.time.LocalDate;
public class CompraCartaoRespostaDTO { private Long id,cartaoId,categoriaId; private String descricao; private BigDecimal valorTotal; private LocalDate dataCompra; private Integer quantidadeParcelas;
 public CompraCartaoRespostaDTO(Long id,String descricao,BigDecimal valorTotal,LocalDate dataCompra,Integer quantidadeParcelas,Long cartaoId,Long categoriaId){this.id=id;this.descricao=descricao;this.valorTotal=valorTotal;this.dataCompra=dataCompra;this.quantidadeParcelas=quantidadeParcelas;this.cartaoId=cartaoId;this.categoriaId=categoriaId;}
 public Long getId(){return id;} public String getDescricao(){return descricao;} public BigDecimal getValorTotal(){return valorTotal;} public LocalDate getDataCompra(){return dataCompra;} public Integer getQuantidadeParcelas(){return quantidadeParcelas;} public Long getCartaoId(){return cartaoId;} public Long getCategoriaId(){return categoriaId;} }
