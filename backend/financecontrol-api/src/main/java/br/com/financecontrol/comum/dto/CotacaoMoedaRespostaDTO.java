
package br.com.financecontrol.comum.dto;

import br.com.financecontrol.comum.enums.Moeda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class CotacaoMoedaRespostaDTO {

    private Long id;
    private Moeda moeda;
    private String descricaoMoeda;
    private String simbolo;
    private LocalDate dataCotacao;
    private BigDecimal cotacaoCompra;
    private BigDecimal cotacaoVenda;
    private LocalDateTime dataAtualizacao;

    public CotacaoMoedaRespostaDTO(
            Long id,
            Moeda moeda,
            String descricaoMoeda,
            String simbolo,
            LocalDate dataCotacao,
            BigDecimal cotacaoCompra,
            BigDecimal cotacaoVenda,
            LocalDateTime dataAtualizacao) {

        this.id = id;
        this.moeda = moeda;
        this.descricaoMoeda = descricaoMoeda;
        this.simbolo = simbolo;
        this.dataCotacao = dataCotacao;
        this.cotacaoCompra = cotacaoCompra;
        this.cotacaoVenda = cotacaoVenda;
        this.dataAtualizacao = dataAtualizacao;
    }

    public Long getId() {
        return id;
    }

    public Moeda getMoeda() {
        return moeda;
    }

    public String getDescricaoMoeda() {
        return descricaoMoeda;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public LocalDate getDataCotacao() {
        return dataCotacao;
    }

    public BigDecimal getCotacaoCompra() {
        return cotacaoCompra;
    }

    public BigDecimal getCotacaoVenda() {
        return cotacaoVenda;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }
}
