
package br.com.financecontrol.categoria.dto;

import br.com.financecontrol.categoria.entity.TipoCategoria;

public class CategoriaRespostaDTO {

    private Long id;
    private String nome;
    private String descricao;
    private TipoCategoria tipoCategoria;
    private Boolean ativa;

    public CategoriaRespostaDTO() {
    }

    public CategoriaRespostaDTO(
            Long id,
            String nome,
            String descricao,
            TipoCategoria tipoCategoria,
            Boolean ativa) {

        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.tipoCategoria = tipoCategoria;
        this.ativa = ativa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public TipoCategoria getTipoCategoria() {
        return tipoCategoria;
    }

    public void setTipoCategoria(TipoCategoria tipoCategoria) {
        this.tipoCategoria = tipoCategoria;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }
}
