
package br.com.financecontrol.categoria.dto;

import br.com.financecontrol.categoria.entity.Categoria;

public class CategoriaMapper {

    public static Categoria paraEntidade(CategoriaCadastroDTO dto) {

        Categoria categoria = new Categoria();

        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setTipoCategoria(dto.getTipoCategoria());
        categoria.setAtiva(dto.getAtiva());

        return categoria;
    }

    public static CategoriaRespostaDTO paraResposta(Categoria categoria) {

        return new CategoriaRespostaDTO(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao(),
                categoria.getTipoCategoria(),
                categoria.getAtiva()
        );
    }
}
