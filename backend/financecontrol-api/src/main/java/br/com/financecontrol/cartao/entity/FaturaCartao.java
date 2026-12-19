package br.com.financecontrol.cartao.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "faturas_cartao", uniqueConstraints = @UniqueConstraint(columnNames = {"cartao_id", "mes_referencia"}))
public class FaturaCartao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "cartao_id", nullable = false) private CartaoCredito cartao;
    @Column(name = "mes_referencia", nullable = false) private LocalDate mesReferencia;
    @Column(name = "data_fechamento", nullable = false) private LocalDate dataFechamento;
    @Column(name = "data_vencimento", nullable = false) private LocalDate dataVencimento;
    @Column(name = "valor_total", nullable = false, precision = 18, scale = 2) private BigDecimal valorTotal = BigDecimal.ZERO;
    @Column(name = "valor_pago", nullable = false, precision = 18, scale = 2) private BigDecimal valorPago = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusFatura status = StatusFatura.ABERTA;
    @OneToMany(mappedBy = "fatura", cascade = CascadeType.ALL) private List<ParcelaCompra> parcelas = new ArrayList<>();
    @OneToMany(mappedBy = "fatura", cascade = CascadeType.ALL) private List<PagamentoFatura> pagamentos = new ArrayList<>();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public CartaoCredito getCartao(){return cartao;} public void setCartao(CartaoCredito v){cartao=v;}
    public LocalDate getMesReferencia(){return mesReferencia;} public void setMesReferencia(LocalDate v){mesReferencia=v;}
    public LocalDate getDataFechamento(){return dataFechamento;} public void setDataFechamento(LocalDate v){dataFechamento=v;}
    public LocalDate getDataVencimento(){return dataVencimento;} public void setDataVencimento(LocalDate v){dataVencimento=v;}
    public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal v){valorTotal=v;}
    public BigDecimal getValorPago(){return valorPago;} public void setValorPago(BigDecimal v){valorPago=v;}
    public StatusFatura getStatus(){return status;} public void setStatus(StatusFatura v){status=v;}
    public List<ParcelaCompra> getParcelas(){return parcelas;} public void setParcelas(List<ParcelaCompra> v){parcelas=v;}
    public List<PagamentoFatura> getPagamentos(){return pagamentos;} public void setPagamentos(List<PagamentoFatura> v){pagamentos=v;}
}
