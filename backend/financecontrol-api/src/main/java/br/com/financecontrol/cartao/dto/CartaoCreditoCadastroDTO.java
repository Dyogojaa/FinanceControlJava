package br.com.financecontrol.cartao.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class CartaoCreditoCadastroDTO {
 @NotBlank private String nome; @NotBlank private String banco; private String bandeira;
 @Pattern(regexp="\\d{4}") private String ultimosQuatroDigitos;
 @NotNull @Positive private BigDecimal limite; @NotNull @Min(1) @Max(31) private Integer diaFechamento;
 @NotNull @Min(1) @Max(31) private Integer diaVencimento; @NotNull private Long contaPagamentoId;
 public String getNome(){return nome;} public void setNome(String v){nome=v;} public String getBanco(){return banco;} public void setBanco(String v){banco=v;}
 public String getBandeira(){return bandeira;} public void setBandeira(String v){bandeira=v;} public String getUltimosQuatroDigitos(){return ultimosQuatroDigitos;} public void setUltimosQuatroDigitos(String v){ultimosQuatroDigitos=v;}
 public BigDecimal getLimite(){return limite;} public void setLimite(BigDecimal v){limite=v;} public Integer getDiaFechamento(){return diaFechamento;} public void setDiaFechamento(Integer v){diaFechamento=v;}
 public Integer getDiaVencimento(){return diaVencimento;} public void setDiaVencimento(Integer v){diaVencimento=v;} public Long getContaPagamentoId(){return contaPagamentoId;} public void setContaPagamentoId(Long v){contaPagamentoId=v;}
}
