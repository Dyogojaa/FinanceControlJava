
package br.com.financecontrol.categoria.service;

import br.com.financecontrol.categoria.dto.CategoriaCadastroDTO;
import br.com.financecontrol.categoria.dto.CategoriaRespostaDTO;

import java.util.List;

public interface ICategoriaService {

    List<CategoriaRespostaDTO> listarTodas();

    CategoriaRespostaDTO buscarPorId(Long id);

    CategoriaRespostaDTO salvar(CategoriaCadastroDTO dto);

    CategoriaRespostaDTO atualizar(Long id, CategoriaCadastroDTO dto);

    void excluir(Long id);
}
