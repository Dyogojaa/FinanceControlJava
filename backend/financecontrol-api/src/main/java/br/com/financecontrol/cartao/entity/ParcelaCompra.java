package br.com.financecontrol.cartao.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "parcelas_compra")
public class ParcelaCompra {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "compra_id", nullable = false) private CompraCartao compra;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fatura_id", nullable = false) private FaturaCartao fatura;
    @Column(name = "numero_parcela", nullable = false) private Integer numeroParcela;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal valor;
    @Column(name = "data_vencimento", nullable = false) private LocalDate dataVencimento;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusParcela status = StatusParcela.PENDENTE;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public CompraCartao getCompra(){return compra;} public void setCompra(CompraCartao v){compra=v;}
    public FaturaCartao getFatura(){return fatura;} public void setFatura(FaturaCartao v){fatura=v;}
    public Integer getNumeroParcela(){return numeroParcela;} public void setNumeroParcela(Integer v){numeroParcela=v;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal v){valor=v;}
    public LocalDate getDataVencimento(){return dataVencimento;} public void setDataVencimento(LocalDate v){dataVencimento=v;}
    public StatusParcela getStatus(){return status;} public void setStatus(StatusParcela v){status=v;}
}
