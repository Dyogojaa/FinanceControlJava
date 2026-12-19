
package br.com.financecontrol.conta.service;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.dto.ContaCadastroDTO;
import br.com.financecontrol.conta.dto.ContaMapper;
import br.com.financecontrol.conta.dto.ContaRespostaDTO;
import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.exception.ContaNaoEncontradaException;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContaService implements IContaService {

    private final ContaRepository contaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public ContaService(
            ContaRepository contaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.contaRepository = contaRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContaRespostaDTO> listarTodas() {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        return contaRepository.findByUsuario_Id(usuario.getId())
                .stream()
                .map(ContaMapper::paraResposta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ContaRespostaDTO buscarPorId(Long id) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Conta conta = contaRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElseThrow(() -> new ContaNaoEncontradaException(id));

        return ContaMapper.paraResposta(conta);
    }

    @Override
    @Transactional
    public ContaRespostaDTO salvar(ContaCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Conta conta = ContaMapper.paraEntidade(dto);

        if (conta.getMoeda() == null) {
            conta.setMoeda(Moeda.BRL);
        }

        conta.setUsuario(usuario);

        Conta contaSalva = contaRepository.save(conta);

        return ContaMapper.paraResposta(contaSalva);
    }

    @Override
    @Transactional
    public ContaRespostaDTO atualizar(Long id, ContaCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Conta conta = contaRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElseThrow(() -> new ContaNaoEncontradaException(id));

        conta.setNome(dto.getNome());
        conta.setNomeBanco(dto.getNomeBanco());
        conta.setTipoConta(dto.getTipoConta());

        conta.setMoeda(dto.getMoeda() != null
                ? dto.getMoeda()
                : Moeda.BRL);

        // O saldo não é alterado pelo cadastro.
        // Ele é atualizado pelas movimentações financeiras.

        conta.setAtiva(dto.getAtiva());

        Conta contaAtualizada = contaRepository.save(conta);

        return ContaMapper.paraResposta(contaAtualizada);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Conta conta = contaRepository
                .findByIdAndUsuario_Id(id, usuario.getId())
                .orElseThrow(() -> new ContaNaoEncontradaException(id));

        // Inativa a conta sem excluir seu histórico financeiro.
        conta.setAtiva(false);

        contaRepository.save(conta);
    }
}
