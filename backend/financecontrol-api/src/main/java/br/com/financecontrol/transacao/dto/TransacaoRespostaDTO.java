
package br.com.financecontrol.transacao.dto;

import br.com.financecontrol.transacao.entity.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransacaoRespostaDTO {

    private Long id;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private TipoTransacao tipoTransacao;
    private Long contaId;
    private String nomeConta;
    private Long categoriaId;
    private String nomeCategoria;

    public TransacaoRespostaDTO() {
    }

    public TransacaoRespostaDTO(
            Long id,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            TipoTransacao tipoTransacao,
            Long contaId,
            String nomeConta,
            Long categoriaId,
            String nomeCategoria) {

        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.tipoTransacao = tipoTransacao;
        this.contaId = contaId;
        this.nomeConta = nomeConta;
        this.categoriaId = categoriaId;
        this.nomeCategoria = nomeCategoria;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public TipoTransacao getTipoTransacao() { return tipoTransacao; }
    public void setTipoTransacao(TipoTransacao tipoTransacao) {
        this.tipoTransacao = tipoTransacao;
    }

    public Long getContaId() { return contaId; }
    public void setContaId(Long contaId) { this.contaId = contaId; }

    public String getNomeConta() { return nomeConta; }
    public void setNomeConta(String nomeConta) { this.nomeConta = nomeConta; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getNomeCategoria() { return nomeCategoria; }
    public void setNomeCategoria(String nomeCategoria) {
        this.nomeCategoria = nomeCategoria;
    }
}
