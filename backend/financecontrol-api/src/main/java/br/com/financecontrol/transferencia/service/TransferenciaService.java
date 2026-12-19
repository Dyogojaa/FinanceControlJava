package br.com.financecontrol.transferencia.service;

import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.comum.exception.RegraNegocioException;
import br.com.financecontrol.exception.ContaNaoEncontradaException;
import br.com.financecontrol.transferencia.dto.TransferenciaCadastroDTO;
import br.com.financecontrol.transferencia.dto.TransferenciaMapper;
import br.com.financecontrol.transferencia.dto.TransferenciaRespostaDTO;
import br.com.financecontrol.transferencia.entity.Transferencia;
import br.com.financecontrol.transferencia.repository.TransferenciaRepository;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferenciaService implements ITransferenciaService {

    private final TransferenciaRepository transferenciaRepository;
    private final ContaRepository contaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public TransferenciaService(
            TransferenciaRepository transferenciaRepository,
            ContaRepository contaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.transferenciaRepository = transferenciaRepository;
        this.contaRepository = contaRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional
    public TransferenciaRespostaDTO cadastrar(TransferenciaCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        if (dto.getValor() == null
                || dto.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "O valor da transferência deve ser maior que zero.");
        }

        Conta contaOrigem = buscarConta(dto.getContaOrigemId(), usuario.getId());
        Conta contaDestino = buscarConta(dto.getContaDestinoId(), usuario.getId());

        if (contaOrigem.getId().equals(contaDestino.getId())) {
            throw new RegraNegocioException(
                    "A conta de origem e destino devem ser diferentes.");
        }

        if (!Boolean.TRUE.equals(contaOrigem.getAtiva())) {
            throw new RegraNegocioException(
                    "A conta de origem está inativa.");
        }

        if (!Boolean.TRUE.equals(contaDestino.getAtiva())) {
            throw new RegraNegocioException(
                    "A conta de destino está inativa.");
        }

        if (contaOrigem.getMoeda() != contaDestino.getMoeda()) {
            throw new RegraNegocioException(
                    "Não é permitido transferir entre contas com moedas diferentes.");
        }

        BigDecimal valor = dto.getValor();

        if (contaOrigem.getSaldo().compareTo(valor) < 0) {
            throw new RegraNegocioException(
                    "Saldo insuficiente na conta de origem.");
        }

        contaOrigem.setSaldo(contaOrigem.getSaldo().subtract(valor));
        contaDestino.setSaldo(contaDestino.getSaldo().add(valor));

        contaRepository.save(contaOrigem);
        contaRepository.save(contaDestino);

        Transferencia transferencia = new Transferencia();
        transferencia.setDescricao(dto.getDescricao());
        transferencia.setValor(valor);
        transferencia.setData(dto.getData());
        transferencia.setContaOrigem(contaOrigem);
        transferencia.setContaDestino(contaDestino);

        Transferencia transferenciaSalva =
                transferenciaRepository.save(transferencia);

        return TransferenciaMapper.paraResposta(transferenciaSalva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransferenciaRespostaDTO> listar() {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        return transferenciaRepository.listarPorUsuario(usuario.getId())
                .stream()
                .map(TransferenciaMapper::paraResposta)
                .toList();
    }

    private Conta buscarConta(Long id, Long usuarioId) {
        return contaRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new ContaNaoEncontradaException(id));
    }
}
