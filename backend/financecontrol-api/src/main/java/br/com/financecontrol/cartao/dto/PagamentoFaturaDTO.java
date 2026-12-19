package br.com.financecontrol.cartao.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public class PagamentoFaturaDTO { @NotNull @Positive private BigDecimal valor; @NotNull private LocalDate dataPagamento; private Long contaId;
 public BigDecimal getValor(){return valor;} public void setValor(BigDecimal v){valor=v;} public LocalDate getDataPagamento(){return dataPagamento;} public void setDataPagamento(LocalDate v){dataPagamento=v;} public Long getContaId(){return contaId;} public void setContaId(Long v){contaId=v;} }
