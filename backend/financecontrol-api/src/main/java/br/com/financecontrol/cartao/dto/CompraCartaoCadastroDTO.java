package br.com.financecontrol.cartao.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal; import java.time.LocalDate;
public class CompraCartaoCadastroDTO {
 @NotBlank private String descricao; @NotNull @Positive private BigDecimal valorTotal;
 @NotNull private LocalDate dataCompra; @NotNull @Min(1) @Max(48) private Integer quantidadeParcelas;
 @NotNull private Long cartaoId; @NotNull private Long categoriaId;
 public String getDescricao(){return descricao;} public void setDescricao(String v){descricao=v;} public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal v){valorTotal=v;}
 public LocalDate getDataCompra(){return dataCompra;} public void setDataCompra(LocalDate v){dataCompra=v;} public Integer getQuantidadeParcelas(){return quantidadeParcelas;} public void setQuantidadeParcelas(Integer v){quantidadeParcelas=v;}
 public Long getCartaoId(){return cartaoId;} public void setCartaoId(Long v){cartaoId=v;} public Long getCategoriaId(){return categoriaId;} public void setCategoriaId(Long v){categoriaId=v;}
}
