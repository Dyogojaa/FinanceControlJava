
package br.com.financecontrol.cartao.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ExtratoCartaoDTO {

    private Long cartaoId;
    private String nomeCartao;
    private BigDecimal limite;
    private BigDecimal limiteUtilizado;
    private BigDecimal limiteDisponivel;

    private List<CompraExtratoDTO> compras;
    private List<FaturaExtratoDTO> faturas;

    public ExtratoCartaoDTO(
            Long cartaoId,
            String nomeCartao,
            BigDecimal limite,
            BigDecimal limiteUtilizado,
            BigDecimal limiteDisponivel,
            List<CompraExtratoDTO> compras,
            List<FaturaExtratoDTO> faturas) {

        this.cartaoId = cartaoId;
        this.nomeCartao = nomeCartao;
        this.limite = limite;
        this.limiteUtilizado = limiteUtilizado;
        this.limiteDisponivel = limiteDisponivel;
        this.compras = compras;
        this.faturas = faturas;
    }

    public Long getCartaoId() { return cartaoId; }
    public String getNomeCartao() { return nomeCartao; }
    public BigDecimal getLimite() { return limite; }
    public BigDecimal getLimiteUtilizado() { return limiteUtilizado; }
    public BigDecimal getLimiteDisponivel() { return limiteDisponivel; }
    public List<CompraExtratoDTO> getCompras() { return compras; }
    public List<FaturaExtratoDTO> getFaturas() { return faturas; }

    public static class CompraExtratoDTO {

        private Long compraId;
        private String descricao;
        private BigDecimal valorTotal;
        private LocalDate dataCompra;
        private Integer quantidadeParcelas;
        private Long categoriaId;

        public CompraExtratoDTO(
                Long compraId,
                String descricao,
                BigDecimal valorTotal,
                LocalDate dataCompra,
                Integer quantidadeParcelas,
                Long categoriaId) {

            this.compraId = compraId;
            this.descricao = descricao;
            this.valorTotal = valorTotal;
            this.dataCompra = dataCompra;
            this.quantidadeParcelas = quantidadeParcelas;
            this.categoriaId = categoriaId;
        }

        public Long getCompraId() { return compraId; }
        public String getDescricao() { return descricao; }
        public BigDecimal getValorTotal() { return valorTotal; }
        public LocalDate getDataCompra() { return dataCompra; }
        public Integer getQuantidadeParcelas() { return quantidadeParcelas; }
        public Long getCategoriaId() { return categoriaId; }
    }

    public static class FaturaExtratoDTO {

        private Long faturaId;
        private LocalDate mesReferencia;
        private LocalDate dataVencimento;
        private BigDecimal valorTotal;
        private BigDecimal valorPago;
        private BigDecimal valorAberto;
        private String status;
        private List<ParcelaExtratoDTO> parcelas;

        public FaturaExtratoDTO(
                Long faturaId,
                LocalDate mesReferencia,
                LocalDate dataVencimento,
                BigDecimal valorTotal,
                BigDecimal valorPago,
                BigDecimal valorAberto,
                String status,
                List<ParcelaExtratoDTO> parcelas) {

            this.faturaId = faturaId;
            this.mesReferencia = mesReferencia;
            this.dataVencimento = dataVencimento;
            this.valorTotal = valorTotal;
            this.valorPago = valorPago;
            this.valorAberto = valorAberto;
            this.status = status;
            this.parcelas = parcelas;
        }

        public Long getFaturaId() { return faturaId; }
        public LocalDate getMesReferencia() { return mesReferencia; }
        public LocalDate getDataVencimento() { return dataVencimento; }
        public BigDecimal getValorTotal() { return valorTotal; }
        public BigDecimal getValorPago() { return valorPago; }
        public BigDecimal getValorAberto() { return valorAberto; }
        public String getStatus() { return status; }
        public List<ParcelaExtratoDTO> getParcelas() { return parcelas; }
    }

    public static class ParcelaExtratoDTO {

        private String descricao;
        private Integer numeroParcela;
        private Integer quantidadeParcelas;
        private BigDecimal valor;
        private LocalDate dataVencimento;
        private String status;

        public ParcelaExtratoDTO(
                String descricao,
                Integer numeroParcela,
                Integer quantidadeParcelas,
                BigDecimal valor,
                LocalDate dataVencimento,
                String status) {

            this.descricao = descricao;
            this.numeroParcela = numeroParcela;
            this.quantidadeParcelas = quantidadeParcelas;
            this.valor = valor;
            this.dataVencimento = dataVencimento;
            this.status = status;
        }

        public String getDescricao() { return descricao; }
        public Integer getNumeroParcela() { return numeroParcela; }
        public Integer getQuantidadeParcelas() { return quantidadeParcelas; }
        public BigDecimal getValor() { return valor; }
        public LocalDate getDataVencimento() { return dataVencimento; }
        public String getStatus() { return status; }
    }
}
