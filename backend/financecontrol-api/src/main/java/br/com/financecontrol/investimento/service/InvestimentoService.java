package br.com.financecontrol.investimento.service;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.comum.exception.RegraNegocioException;
import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.exception.ContaNaoEncontradaException;
import br.com.financecontrol.investimento.dto.*;
import br.com.financecontrol.investimento.entity.Investimento;
import br.com.financecontrol.investimento.entity.ResgateInvestimento;
import br.com.financecontrol.investimento.repository.InvestimentoRepository;
import br.com.financecontrol.investimento.repository.ResgateInvestimentoRepository;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InvestimentoService implements IInvestimentoService {

    private final InvestimentoRepository investimentoRepository;
    private final ResgateInvestimentoRepository resgateRepository;
    private final ContaRepository contaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public InvestimentoService(
            InvestimentoRepository investimentoRepository,
            ResgateInvestimentoRepository resgateRepository,
            ContaRepository contaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.investimentoRepository = investimentoRepository;
        this.resgateRepository = resgateRepository;
        this.contaRepository = contaRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional
    public InvestimentoRespostaDTO cadastrar(InvestimentoCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();
        Conta conta = buscarConta(dto.getContaOrigemId(), usuario.getId());

        if (!Boolean.TRUE.equals(conta.getAtiva())) {
            throw new RegraNegocioException(
                    "Não é possível investir utilizando uma conta inativa.");
        }

        Moeda moedaInvestimento = dto.getMoeda() != null
                ? dto.getMoeda()
                : Moeda.BRL;

        if (conta.getMoeda() != moedaInvestimento) {
            throw new RegraNegocioException(
                    "A moeda do investimento deve ser igual à moeda da conta de origem.");
        }

        if (dto.getDataVencimento() != null
                && !dto.getDataVencimento().isAfter(dto.getDataAplicacao())) {
            throw new RegraNegocioException(
                    "A data de vencimento deve ser posterior à aplicação.");
        }

        BigDecimal valor = dto.getValorAplicado();

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "O valor aplicado deve ser maior que zero.");
        }

        if (conta.getSaldo().compareTo(valor) < 0) {
            throw new RegraNegocioException(
                    "Saldo insuficiente para realizar o investimento.");
        }

        conta.setSaldo(conta.getSaldo().subtract(valor));
        contaRepository.save(conta);

        Investimento investimento = new Investimento();
        investimento.setNome(dto.getNome());
        investimento.setNomeInstituicao(dto.getNomeInstituicao());
        investimento.setTipoInvestimento(dto.getTipoInvestimento());
        investimento.setIndexador(dto.getIndexador());
        investimento.setTaxaPercentual(dto.getTaxaPercentual());
        investimento.setValorAplicado(valor);
        investimento.setMoeda(moedaInvestimento);
        investimento.setDataAplicacao(dto.getDataAplicacao());
        investimento.setDataVencimento(dto.getDataVencimento());
        investimento.setLiquidezDiaria(dto.getLiquidezDiaria());
        investimento.setContaOrigem(conta);

        investimentoRepository.save(investimento);

        return InvestimentoMapper.paraResposta(investimento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvestimentoRespostaDTO> listar() {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        return investimentoRepository.listarPorUsuario(usuario.getId())
                .stream()
                .map(InvestimentoMapper::paraResposta)
                .toList();
    }

    @Override
    @Transactional
    public ResgateRespostaDTO resgatar(ResgateCadastroDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Investimento investimento = investimentoRepository
                .findByIdAndContaOrigem_Usuario_Id(
                        dto.getInvestimentoId(), usuario.getId())
                .orElseThrow(() -> new RegraNegocioException(
                        "Investimento não encontrado."));

        Conta contaDestino = buscarConta(dto.getContaDestinoId(), usuario.getId());

        if (!Boolean.TRUE.equals(contaDestino.getAtiva())) {
            throw new RegraNegocioException(
                    "A conta de destino está inativa.");
        }

        if (dto.getValor() == null
                || dto.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "O valor do resgate deve ser maior que zero.");
        }

        if (contaDestino.getMoeda() != investimento.getMoeda()) {
            throw new RegraNegocioException(
                    "A moeda da conta de destino deve ser igual à moeda do investimento.");
        }

        if (dto.getDataResgate().isBefore(investimento.getDataAplicacao())) {
            throw new RegraNegocioException(
                    "A data do resgate não pode ser anterior à data da aplicação.");
        }

        BigDecimal totalResgatado =
                resgateRepository.somarResgatesPorInvestimento(
                        investimento.getId(), usuario.getId());

        BigDecimal saldoDisponivel =
                investimento.getValorAplicado().subtract(totalResgatado);

        if (dto.getValor().compareTo(saldoDisponivel) > 0) {
            throw new RegraNegocioException(
                    "O valor do resgate ultrapassa o saldo disponível: "
                            + saldoDisponivel);
        }

        contaDestino.setSaldo(contaDestino.getSaldo().add(dto.getValor()));
        contaRepository.save(contaDestino);

        ResgateInvestimento resgate = new ResgateInvestimento();
        resgate.setInvestimento(investimento);
        resgate.setContaDestino(contaDestino);
        resgate.setValor(dto.getValor());
        resgate.setDataResgate(dto.getDataResgate());
        resgate.setDescricao(dto.getDescricao());

        resgateRepository.save(resgate);

        return ResgateInvestimentoMapper.paraResposta(resgate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResgateRespostaDTO> listarResgates(Long investimentoId) {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();

        Investimento investimento = investimentoRepository
                .findByIdAndContaOrigem_Usuario_Id(
                        investimentoId, usuario.getId())
                .orElseThrow(() -> new RegraNegocioException(
                        "Investimento não encontrado."));

        return resgateRepository
                .listarPorInvestimentoEUsuario(
                        investimento.getId(), usuario.getId())
                .stream()
                .map(ResgateInvestimentoMapper::paraResposta)
                .toList();
    }

    private Conta buscarConta(Long id, Long usuarioId) {
        return contaRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new ContaNaoEncontradaException(id));
    }
}
