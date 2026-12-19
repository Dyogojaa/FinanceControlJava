package br.com.financecontrol.relatorio.service;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.investimento.entity.Investimento;
import br.com.financecontrol.investimento.repository.InvestimentoRepository;
import br.com.financecontrol.investimento.repository.ResgateInvestimentoRepository;
import br.com.financecontrol.relatorio.dto.*;
import br.com.financecontrol.transacao.entity.TipoTransacao;
import br.com.financecontrol.transacao.entity.Transacao;
import br.com.financecontrol.transacao.repository.TransacaoRepository;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RelatorioService implements IRelatorioService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final TransacaoRepository transacaoRepository;
    private final ContaRepository contaRepository;
    private final InvestimentoRepository investimentoRepository;
    private final ResgateInvestimentoRepository resgateRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public RelatorioService(
            TransacaoRepository transacaoRepository,
            ContaRepository contaRepository,
            InvestimentoRepository investimentoRepository,
            ResgateInvestimentoRepository resgateRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.transacaoRepository = transacaoRepository;
        this.contaRepository = contaRepository;
        this.investimentoRepository = investimentoRepository;
        this.resgateRepository = resgateRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public ExtratoFinanceiroDTO obterExtrato(LocalDate dataInicio, LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);
        Long usuarioId = obterUsuarioId();
        List<Transacao> transacoes = buscarTransacoes(usuarioId, dataInicio, dataFim);

        Map<Moeda, Totais> totais = new EnumMap<>(Moeda.class);
        for (Transacao transacao : transacoes) {
            Totais acumulado = totais.computeIfAbsent(
                    transacao.getConta().getMoeda(), moeda -> new Totais());
            acumular(acumulado, transacao);
        }

        List<ExtratoFinanceiroDTO.TotalPorMoeda> totaisDTO = totais.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new ExtratoFinanceiroDTO.TotalPorMoeda(
                        entry.getKey(), entry.getValue().receitas,
                        entry.getValue().despesas,
                        entry.getValue().receitas.subtract(entry.getValue().despesas)))
                .toList();

        List<ExtratoFinanceiroDTO.Lancamento> lancamentos = transacoes.stream()
                .sorted(Comparator.comparing(Transacao::getData)
                        .thenComparing(Transacao::getId))
                .map(t -> new ExtratoFinanceiroDTO.Lancamento(
                        t.getId(), t.getDescricao(), t.getData(), t.getTipoTransacao(),
                        t.getValor(), t.getConta().getMoeda(), t.getConta().getId(),
                        t.getConta().getNome(), nomeBanco(t.getConta()),
                        t.getCategoria().getId(), t.getCategoria().getNome()))
                .toList();

        return new ExtratoFinanceiroDTO(dataInicio, dataFim, totaisDTO, lancamentos);
    }

    @Override
    @Transactional(readOnly = true)
    public MovimentacaoPorContaDTO obterMovimentacoesPorConta(
            LocalDate dataInicio, LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);
        List<Transacao> transacoes = buscarTransacoes(
                obterUsuarioId(), dataInicio, dataFim);

        Map<Long, ContaAgrupada> agrupadas = new HashMap<>();
        for (Transacao transacao : transacoes) {
            Conta conta = transacao.getConta();
            ContaAgrupada grupo = agrupadas.computeIfAbsent(conta.getId(),
                    id -> new ContaAgrupada(conta));
            grupo.quantidade++;
            acumular(grupo.totais, transacao);
        }

        List<MovimentacaoPorContaDTO.ContaResumo> resultado = agrupadas.values().stream()
                .map(g -> new MovimentacaoPorContaDTO.ContaResumo(
                        g.conta.getId(), g.conta.getNome(), nomeBanco(g.conta),
                        g.conta.getMoeda(), g.totais.receitas, g.totais.despesas,
                        g.totais.receitas.subtract(g.totais.despesas), g.quantidade))
                .sorted(Comparator.comparing(MovimentacaoPorContaDTO.ContaResumo::nomeBanco)
                        .thenComparing(MovimentacaoPorContaDTO.ContaResumo::nomeConta))
                .toList();

        return new MovimentacaoPorContaDTO(dataInicio, dataFim, resultado);
    }

    @Override
    @Transactional(readOnly = true)
    public DespesasPorCategoriaDTO obterDespesasPorCategoria(
            LocalDate dataInicio, LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);
        List<Transacao> transacoes = buscarTransacoes(
                obterUsuarioId(), dataInicio, dataFim);

        Map<CategoriaMoeda, BigDecimal> valores = new HashMap<>();
        Map<Moeda, BigDecimal> totaisPorMoeda = new EnumMap<>(Moeda.class);

        for (Transacao transacao : transacoes) {
            if (transacao.getTipoTransacao() != TipoTransacao.DESPESA) continue;
            Moeda moeda = transacao.getConta().getMoeda();
            CategoriaMoeda chave = new CategoriaMoeda(
                    transacao.getCategoria().getId(),
                    transacao.getCategoria().getNome(), moeda);
            valores.merge(chave, transacao.getValor(), BigDecimal::add);
            totaisPorMoeda.merge(moeda, transacao.getValor(), BigDecimal::add);
        }

        List<DespesasPorCategoriaDTO.CategoriaResumo> resultado = valores.entrySet().stream()
                .map(entry -> {
                    BigDecimal totalMoeda = totaisPorMoeda.get(entry.getKey().moeda());
                    BigDecimal percentual = totalMoeda.signum() == 0 ? ZERO
                            : entry.getValue().multiply(BigDecimal.valueOf(100))
                            .divide(totalMoeda, 2, RoundingMode.HALF_UP);
                    return new DespesasPorCategoriaDTO.CategoriaResumo(
                            entry.getKey().categoriaId(), entry.getKey().nomeCategoria(),
                            entry.getKey().moeda(), entry.getValue(), percentual);
                })
                .sorted(Comparator.comparing(DespesasPorCategoriaDTO.CategoriaResumo::moeda)
                        .thenComparing(DespesasPorCategoriaDTO.CategoriaResumo::totalDespesas,
                                Comparator.reverseOrder()))
                .toList();

        return new DespesasPorCategoriaDTO(dataInicio, dataFim, resultado);
    }

    @Override
    @Transactional(readOnly = true)
    public EvolucaoMensalDTO obterEvolucaoMensal(int ano) {
        if (ano < 1900 || ano > 9999) {
            throw new IllegalArgumentException("O ano informado é inválido.");
        }
        Long usuarioId = obterUsuarioId();
        List<Transacao> transacoes = buscarTransacoes(usuarioId,
                LocalDate.of(ano, 1, 1), LocalDate.of(ano, 12, 31));

        Set<Moeda> moedas = transacoes.stream()
                .map(t -> t.getConta().getMoeda())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Moeda.class)));

        List<EvolucaoMensalDTO.MesResumo> meses = new ArrayList<>();
        for (Moeda moeda : moedas) {
            for (int numeroMes = 1; numeroMes <= 12; numeroMes++) {
                YearMonth mes = YearMonth.of(ano, numeroMes);
                Totais totais = new Totais();
                for (Transacao transacao : transacoes) {
                    if (transacao.getConta().getMoeda() == moeda
                            && YearMonth.from(transacao.getData()).equals(mes)) {
                        acumular(totais, transacao);
                    }
                }
                meses.add(new EvolucaoMensalDTO.MesResumo(mes, moeda,
                        totais.receitas, totais.despesas,
                        totais.receitas.subtract(totais.despesas)));
            }
        }
        return new EvolucaoMensalDTO(ano, List.copyOf(meses));
    }

    @Override
    @Transactional(readOnly = true)
    public PosicaoPatrimonialDTO obterPosicaoPatrimonial() {
        Long usuarioId = obterUsuarioId();
        List<Conta> contas = contaRepository.findByUsuario_IdAndAtivaTrue(usuarioId);
        List<Investimento> investimentos = investimentoRepository.listarPorUsuario(usuarioId);

        Map<Moeda, BigDecimal> saldosContas = new EnumMap<>(Moeda.class);
        for (Conta conta : contas) {
            saldosContas.merge(conta.getMoeda(), conta.getSaldo(), BigDecimal::add);
        }

        Map<Moeda, BigDecimal> saldosInvestidos = new EnumMap<>(Moeda.class);
        for (Investimento investimento : investimentos) {
            BigDecimal resgatado = resgateRepository.somarResgatesPorInvestimento(
                    investimento.getId(), usuarioId);
            BigDecimal liquido = investimento.getValorAplicado().subtract(resgatado);
            if (liquido.signum() > 0) {
                saldosInvestidos.merge(investimento.getMoeda(), liquido, BigDecimal::add);
            }
        }

        Set<Moeda> moedas = EnumSet.noneOf(Moeda.class);
        moedas.addAll(saldosContas.keySet());
        moedas.addAll(saldosInvestidos.keySet());

        List<PosicaoPatrimonialDTO.PosicaoMoeda> posicoes = moedas.stream().sorted()
                .map(moeda -> {
                    BigDecimal saldo = saldosContas.getOrDefault(moeda, ZERO);
                    BigDecimal investido = saldosInvestidos.getOrDefault(moeda, ZERO);
                    return new PosicaoPatrimonialDTO.PosicaoMoeda(
                            moeda, saldo, investido, saldo.add(investido));
                }).toList();

        return new PosicaoPatrimonialDTO(posicoes);
    }

    private Long obterUsuarioId() {
        Usuario usuario = usuarioAutenticadoService.obterUsuario();
        return usuario.getId();
    }

    private List<Transacao> buscarTransacoes(
            Long usuarioId, LocalDate dataInicio, LocalDate dataFim) {
        return transacaoRepository.findAllByContaUsuarioIdAndDataBetween(
                usuarioId, dataInicio, dataFim);
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new IllegalArgumentException(
                    "As datas inicial e final são obrigatórias.");
        }
        if (dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final.");
        }
    }

    private void acumular(Totais totais, Transacao transacao) {
        if (transacao.getTipoTransacao() == TipoTransacao.RECEITA) {
            totais.receitas = totais.receitas.add(transacao.getValor());
        } else if (transacao.getTipoTransacao() == TipoTransacao.DESPESA) {
            totais.despesas = totais.despesas.add(transacao.getValor());
        }
    }

    private String nomeBanco(Conta conta) {
        return conta.getNomeBanco() == null || conta.getNomeBanco().isBlank()
                ? "Não informado" : conta.getNomeBanco();
    }

    private static class Totais {
        private BigDecimal receitas = ZERO;
        private BigDecimal despesas = ZERO;
    }

    private static class ContaAgrupada {
        private final Conta conta;
        private final Totais totais = new Totais();
        private long quantidade;
        private ContaAgrupada(Conta conta) { this.conta = conta; }
    }

    private record CategoriaMoeda(Long categoriaId, String nomeCategoria, Moeda moeda) {}
}
