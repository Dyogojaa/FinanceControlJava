
package br.com.financecontrol.categoria.service;

import br.com.financecontrol.categoria.dto.CategoriaCadastroDTO;
import br.com.financecontrol.categoria.dto.CategoriaMapper;
import br.com.financecontrol.categoria.dto.CategoriaRespostaDTO;
import br.com.financecontrol.categoria.entity.Categoria;
import br.com.financecontrol.categoria.repository.CategoriaRepository;
import br.com.financecontrol.exception.CategoriaNaoEncontradaException;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService implements ICategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaRespostaDTO> listarTodas() {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        return categoriaRepository.findByUsuario_Id(usuario.getId())
                .stream()
                .map(CategoriaMapper::paraResposta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaRespostaDTO buscarPorId(Long id) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Categoria categoria = categoriaRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));

        return CategoriaMapper.paraResposta(categoria);
    }

    @Override
    @Transactional
    public CategoriaRespostaDTO salvar(CategoriaCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Categoria categoria = CategoriaMapper.paraEntidade(dto);

        categoria.setUsuario(usuario);

        Categoria categoriaSalva = categoriaRepository.save(categoria);

        return CategoriaMapper.paraResposta(categoriaSalva);
    }

    @Override
    @Transactional
    public CategoriaRespostaDTO atualizar(Long id, CategoriaCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Categoria categoria = categoriaRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));

        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setTipoCategoria(dto.getTipoCategoria());
        categoria.setAtiva(dto.getAtiva());

        Categoria categoriaAtualizada = categoriaRepository.save(categoria);

        return CategoriaMapper.paraResposta(categoriaAtualizada);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Categoria categoria = categoriaRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));

        categoriaRepository.delete(categoria);
    }
}
