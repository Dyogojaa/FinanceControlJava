
package br.com.financecontrol.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardRespostaDTO {

    private BigDecimal saldoTotal;
    private BigDecimal totalInvestido;
    private BigDecimal patrimonioTotal;

    private BigDecimal totalReceitas;
    private BigDecimal totalDespesas;
    private BigDecimal saldoMes;

    private Long quantidadeContas;
    private Long quantidadeTransacoes;

    private List<EvolucaoMensalDTO> evolucaoMensal;
    private List<DespesasPorCategoriaDTO> despesasPorCategoria;
    private List<SaldoPorBancoDTO> saldoPorBanco;
    private List<ResultadoPorBancoDTO> resultadoPorBanco;

    public DashboardRespostaDTO() {
    }

    public DashboardRespostaDTO(
            BigDecimal saldoTotal,
            BigDecimal totalInvestido,
            BigDecimal patrimonioTotal,
            BigDecimal totalReceitas,
            BigDecimal totalDespesas,
            BigDecimal saldoMes,
            Long quantidadeContas,
            Long quantidadeTransacoes,
            List<EvolucaoMensalDTO> evolucaoMensal,
            List<DespesasPorCategoriaDTO> despesasPorCategoria,
            List<SaldoPorBancoDTO> saldoPorBanco,
            List<ResultadoPorBancoDTO> resultadoPorBanco) {

        this.saldoTotal = saldoTotal;
        this.totalInvestido = totalInvestido;
        this.patrimonioTotal = patrimonioTotal;
        this.totalReceitas = totalReceitas;
        this.totalDespesas = totalDespesas;
        this.saldoMes = saldoMes;
        this.quantidadeContas = quantidadeContas;
        this.quantidadeTransacoes = quantidadeTransacoes;
        this.evolucaoMensal = evolucaoMensal;
        this.despesasPorCategoria = despesasPorCategoria;
        this.saldoPorBanco = saldoPorBanco;
        this.resultadoPorBanco = resultadoPorBanco;
    }

    public BigDecimal getSaldoTotal() {
        return saldoTotal;
    }

    public void setSaldoTotal(BigDecimal saldoTotal) {
        this.saldoTotal = saldoTotal;
    }

    public BigDecimal getTotalInvestido() {
        return totalInvestido;
    }

    public void setTotalInvestido(BigDecimal totalInvestido) {
        this.totalInvestido = totalInvestido;
    }

    public BigDecimal getPatrimonioTotal() {
        return patrimonioTotal;
    }

    public void setPatrimonioTotal(BigDecimal patrimonioTotal) {
        this.patrimonioTotal = patrimonioTotal;
    }

    public BigDecimal getTotalReceitas() {
        return totalReceitas;
    }

    public void setTotalReceitas(BigDecimal totalReceitas) {
        this.totalReceitas = totalReceitas;
    }

    public BigDecimal getTotalDespesas() {
        return totalDespesas;
    }

    public void setTotalDespesas(BigDecimal totalDespesas) {
        this.totalDespesas = totalDespesas;
    }

    public BigDecimal getSaldoMes() {
        return saldoMes;
    }

    public void setSaldoMes(BigDecimal saldoMes) {
        this.saldoMes = saldoMes;
    }

    public Long getQuantidadeContas() {
        return quantidadeContas;
    }

    public void setQuantidadeContas(Long quantidadeContas) {
        this.quantidadeContas = quantidadeContas;
    }

    public Long getQuantidadeTransacoes() {
        return quantidadeTransacoes;
    }

    public void setQuantidadeTransacoes(Long quantidadeTransacoes) {
        this.quantidadeTransacoes = quantidadeTransacoes;
    }

    public List<EvolucaoMensalDTO> getEvolucaoMensal() {
        return evolucaoMensal;
    }

    public void setEvolucaoMensal(List<EvolucaoMensalDTO> evolucaoMensal) {
        this.evolucaoMensal = evolucaoMensal;
    }

    public List<DespesasPorCategoriaDTO> getDespesasPorCategoria() {
        return despesasPorCategoria;
    }

    public void setDespesasPorCategoria(
            List<DespesasPorCategoriaDTO> despesasPorCategoria) {
        this.despesasPorCategoria = despesasPorCategoria;
    }

    public List<SaldoPorBancoDTO> getSaldoPorBanco() {
        return saldoPorBanco;
    }

    public void setSaldoPorBanco(List<SaldoPorBancoDTO> saldoPorBanco) {
        this.saldoPorBanco = saldoPorBanco;
    }

    public List<ResultadoPorBancoDTO> getResultadoPorBanco() {
        return resultadoPorBanco;
    }

    public void setResultadoPorBanco(
            List<ResultadoPorBancoDTO> resultadoPorBanco) {
        this.resultadoPorBanco = resultadoPorBanco;
    }
}
