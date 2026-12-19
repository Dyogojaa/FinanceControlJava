
package br.com.financecontrol.dashboard.service;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.dashboard.dto.*;
import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.transacao.entity.TipoTransacao;
import br.com.financecontrol.transacao.entity.Transacao;
import br.com.financecontrol.transacao.repository.TransacaoRepository;
import br.com.financecontrol.investimento.entity.Investimento;
import br.com.financecontrol.investimento.repository.InvestimentoRepository;
import br.com.financecontrol.investimento.repository.ResgateInvestimentoRepository;
import br.com.financecontrol.comum.dto.CotacaoMoedaRespostaDTO;
import br.com.financecontrol.comum.service.ICotacaoMoedaService;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class DashboardService implements IDashboardService {

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;
    private final InvestimentoRepository investimentoRepository;
    private final ResgateInvestimentoRepository resgateInvestimentoRepository;
    private final ICotacaoMoedaService cotacaoMoedaService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public DashboardService(
            ContaRepository contaRepository,
            TransacaoRepository transacaoRepository,
            InvestimentoRepository investimentoRepository,
            ResgateInvestimentoRepository resgateInvestimentoRepository,
            ICotacaoMoedaService cotacaoMoedaService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
        this.investimentoRepository = investimentoRepository;
        this.resgateInvestimentoRepository = resgateInvestimentoRepository;
        this.cotacaoMoedaService = cotacaoMoedaService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardRespostaDTO obterResumo() {

        // Identificar usuário autenticado
        Usuario usuario = usuarioAutenticadoService.obterUsuario();
        Long usuarioId = usuario.getId();

        // Buscar somente contas ativas do usuário
        List<Conta> contas =
                contaRepository.findByUsuario_IdAndAtivaTrue(usuarioId);

        // Buscar somente investimentos do usuário
        List<Investimento> investimentos =
                investimentoRepository.listarPorUsuario(usuarioId);

        // Definir período dos últimos 12 meses
        YearMonth mesAtual = YearMonth.now();
        YearMonth primeiroMes = mesAtual.minusMonths(11);

        LocalDate inicioPeriodo = primeiroMes.atDay(1);
        LocalDate fimPeriodo = mesAtual.atEndOfMonth();

        // Buscar transações do usuário no período
        List<Transacao> transacoes =
                transacaoRepository.findAllByContaUsuarioIdAndDataBetween(
                        usuarioId,
                        inicioPeriodo,
                        fimPeriodo
                );

        // Filtrar transações do mês atual
        List<Transacao> transacoesMesAtual = transacoes.stream()
                .filter(transacao ->
                        YearMonth.from(transacao.getData()).equals(mesAtual))
                .toList();

        // Calcular saldo disponível nas contas
        BigDecimal saldoTotal = contas.stream()
                .map(conta -> converterParaBRL(
                        conta.getSaldo(),
                        conta.getMoeda()
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calcular patrimônio investido convertido para BRL
        BigDecimal totalInvestido = calcularTotalInvestido(investimentos, usuarioId);

        // Patrimônio total considera contas e investimentos líquidos
        BigDecimal patrimonioTotal = saldoTotal.add(totalInvestido);

        // Calcular receitas do mês
        BigDecimal totalReceitas = somarPorTipo(
                transacoesMesAtual,
                TipoTransacao.RECEITA
        );

        // Calcular despesas do mês
        BigDecimal totalDespesas = somarPorTipo(
                transacoesMesAtual,
                TipoTransacao.DESPESA
        );

        // Resultado financeiro do mês
        BigDecimal saldoMes = totalReceitas.subtract(totalDespesas);

        // Evolução financeira dos últimos 12 meses
        List<EvolucaoMensalDTO> evolucaoMensal =
                calcularEvolucaoMensal(transacoes, primeiroMes);

        // Despesas agrupadas por categoria
        List<DespesasPorCategoriaDTO> despesasPorCategoria =
                calcularDespesasPorCategoria(transacoesMesAtual);

        // Saldo disponível agrupado por banco
        List<SaldoPorBancoDTO> saldoPorBanco =
                calcularSaldoPorBanco(contas);

        // Receitas e despesas agrupadas por banco
        List<ResultadoPorBancoDTO> resultadoPorBanco =
                calcularResultadoPorBanco(transacoesMesAtual);

        // Montar resposta do Dashboard
        return new DashboardRespostaDTO(
                saldoTotal,
                totalInvestido,
                patrimonioTotal,
                totalReceitas,
                totalDespesas,
                saldoMes,
                (long) contas.size(),
                (long) transacoesMesAtual.size(),
                evolucaoMensal,
                despesasPorCategoria,
                saldoPorBanco,
                resultadoPorBanco
        );
    }

    // Calcula investimentos líquidos e converte para BRL pela PTAX
    private BigDecimal calcularTotalInvestido(
            List<Investimento> investimentos, Long usuarioId) {

        return investimentos.stream()
                .map(investimento -> {

                    // Somar resgates do investimento individualmente
                    BigDecimal totalResgatado =
                            resgateInvestimentoRepository
                                    .somarResgatesPorInvestimento(
                                            investimento.getId(), usuarioId
                                    );

                    // Calcular saldo restante na moeda original
                    BigDecimal saldoInvestido =
                            investimento.getValorAplicado()
                                    .subtract(totalResgatado);

                    if (saldoInvestido.signum() <= 0) {
                        return BigDecimal.ZERO;
                    }

                    // Consultar última cotação disponível
                    CotacaoMoedaRespostaDTO cotacao =
                            cotacaoMoedaService.obterUltimaCotacao(
                                    investimento.getMoeda()
                            );

                    // Converter saldo investido para BRL
                    return saldoInvestido
                            .multiply(cotacao.getCotacaoCompra())
                            .setScale(2, RoundingMode.HALF_UP);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Soma receitas ou despesas
    private BigDecimal somarPorTipo(
            List<Transacao> transacoes,
            TipoTransacao tipo) {

        return transacoes.stream()
                .filter(transacao ->
                        transacao.getTipoTransacao() == tipo)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Calcula evolução financeira mensal
    private List<EvolucaoMensalDTO> calcularEvolucaoMensal(
            List<Transacao> transacoes,
            YearMonth primeiroMes) {

        Map<YearMonth, BigDecimal[]> valoresPorMes =
                new LinkedHashMap<>();

        // Inicializar os 12 meses com valores zerados
        for (int i = 0; i < 12; i++) {

            YearMonth mes = primeiroMes.plusMonths(i);

            valoresPorMes.put(
                    mes,
                    new BigDecimal[]{
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    }
            );
        }

        // Distribuir receitas e despesas por mês
        for (Transacao transacao : transacoes) {

            YearMonth mes = YearMonth.from(transacao.getData());

            BigDecimal[] valores = valoresPorMes.get(mes);

            if (valores == null) {
                continue;
            }

            if (transacao.getTipoTransacao() == TipoTransacao.RECEITA) {

                valores[0] = valores[0].add(transacao.getValor());

            } else if (transacao.getTipoTransacao() == TipoTransacao.DESPESA) {

                valores[1] = valores[1].add(transacao.getValor());
            }
        }

        return valoresPorMes.entrySet().stream()
                .map(entry -> new EvolucaoMensalDTO(
                        entry.getKey(),
                        entry.getValue()[0],
                        entry.getValue()[1]
                ))
                .toList();
    }

    // Agrupa despesas por categoria
    private List<DespesasPorCategoriaDTO> calcularDespesasPorCategoria(
            List<Transacao> transacoes) {

        Map<String, BigDecimal> despesas = new HashMap<>();

        for (Transacao transacao : transacoes) {

            if (transacao.getTipoTransacao() != TipoTransacao.DESPESA) {
                continue;
            }

            String categoria = transacao.getCategoria().getNome();

            despesas.merge(
                    categoria,
                    transacao.getValor(),
                    BigDecimal::add
            );
        }

        return despesas.entrySet().stream()
                .map(entry -> new DespesasPorCategoriaDTO(
                        entry.getKey(),
                        entry.getValue()
                ))
                .sorted(
                        Comparator.comparing(
                                DespesasPorCategoriaDTO::getValor
                        ).reversed()
                )
                .toList();
    }

    // Agrupa saldos disponíveis por banco, convertidos para BRL
    private List<SaldoPorBancoDTO> calcularSaldoPorBanco(
            List<Conta> contas) {

        Map<String, BigDecimal> saldos = new HashMap<>();

        for (Conta conta : contas) {

            String banco = obterNomeBanco(conta);

            BigDecimal saldoConvertido = converterParaBRL(
                    conta.getSaldo(),
                    conta.getMoeda()
            );

            saldos.merge(
                    banco,
                    saldoConvertido,
                    BigDecimal::add
            );
        }

        return saldos.entrySet().stream()
                .map(entry -> new SaldoPorBancoDTO(
                        entry.getKey(),
                        entry.getValue()
                ))
                .sorted(
                        Comparator.comparing(
                                SaldoPorBancoDTO::getSaldo
                        ).reversed()
                )
                .toList();
    }

    // Agrupa receitas e despesas por banco
    private List<ResultadoPorBancoDTO> calcularResultadoPorBanco(
            List<Transacao> transacoes) {

        Map<String, BigDecimal[]> resultados = new HashMap<>();

        for (Transacao transacao : transacoes) {

            String banco = obterNomeBanco(transacao.getConta());

            BigDecimal[] valores = resultados.computeIfAbsent(
                    banco,
                    chave -> new BigDecimal[]{
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    }
            );

            if (transacao.getTipoTransacao() == TipoTransacao.RECEITA) {

                valores[0] = valores[0].add(transacao.getValor());

            } else if (transacao.getTipoTransacao() == TipoTransacao.DESPESA) {

                valores[1] = valores[1].add(transacao.getValor());
            }
        }

        return resultados.entrySet().stream()
                .map(entry -> new ResultadoPorBancoDTO(
                        entry.getKey(),
                        entry.getValue()[0],
                        entry.getValue()[1]
                ))
                .sorted(
                        Comparator.comparing(
                                ResultadoPorBancoDTO::getReceitas
                        ).reversed()
                )
                .toList();
    }

    // Obtém o nome do banco
    private String obterNomeBanco(Conta conta) {

        if (conta.getNomeBanco() == null
                || conta.getNomeBanco().isBlank()) {

            return "Não informado";
        }

        return conta.getNomeBanco();
    }

    // Converte qualquer saldo para BRL utilizando a última PTAX
    private BigDecimal converterParaBRL(
            BigDecimal valor,
            Moeda moeda) {

        if (moeda == Moeda.BRL) {
            return valor.setScale(2, RoundingMode.HALF_UP);
        }

        CotacaoMoedaRespostaDTO cotacao =
                cotacaoMoedaService.obterUltimaCotacao(moeda);

        return valor
                .multiply(cotacao.getCotacaoCompra())
                .setScale(2, RoundingMode.HALF_UP);
    }
}
