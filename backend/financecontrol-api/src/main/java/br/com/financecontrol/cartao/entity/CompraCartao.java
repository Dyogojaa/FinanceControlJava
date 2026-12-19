package br.com.financecontrol.cartao.entity;

import br.com.financecontrol.categoria.entity.Categoria;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "compras_cartao")
public class CompraCartao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 150) private String descricao;
    @Column(name = "valor_total", nullable = false, precision = 18, scale = 2) private BigDecimal valorTotal;
    @Column(name = "data_compra", nullable = false) private LocalDate dataCompra;
    @Column(name = "quantidade_parcelas", nullable = false) private Integer quantidadeParcelas;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "cartao_id", nullable = false) private CartaoCredito cartao;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "categoria_id", nullable = false) private Categoria categoria;
    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true) private List<ParcelaCompra> parcelas = new ArrayList<>();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getDescricao(){return descricao;} public void setDescricao(String v){descricao=v;}
    public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal v){valorTotal=v;}
    public LocalDate getDataCompra(){return dataCompra;} public void setDataCompra(LocalDate v){dataCompra=v;}
    public Integer getQuantidadeParcelas(){return quantidadeParcelas;} public void setQuantidadeParcelas(Integer v){quantidadeParcelas=v;}
    public CartaoCredito getCartao(){return cartao;} public void setCartao(CartaoCredito v){cartao=v;}
    public Categoria getCategoria(){return categoria;} public void setCategoria(Categoria v){categoria=v;}
    public List<ParcelaCompra> getParcelas(){return parcelas;} public void setParcelas(List<ParcelaCompra> v){parcelas=v;}
}
