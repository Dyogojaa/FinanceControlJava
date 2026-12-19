package br.com.financecontrol.relatorio.controller;

import br.com.financecontrol.relatorio.dto.*;
import br.com.financecontrol.relatorio.service.IRelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final IRelatorioService relatorioService;

    public RelatorioController(IRelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/extrato")
    public ExtratoFinanceiroDTO obterExtrato(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFim) {
        return relatorioService.obterExtrato(dataInicio, dataFim);
    }

    @GetMapping("/movimentacoes-por-conta")
    public MovimentacaoPorContaDTO obterMovimentacoesPorConta(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFim) {
        return relatorioService.obterMovimentacoesPorConta(dataInicio, dataFim);
    }

    @GetMapping("/despesas-por-categoria")
    public DespesasPorCategoriaDTO obterDespesasPorCategoria(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFim) {
        return relatorioService.obterDespesasPorCategoria(dataInicio, dataFim);
    }

    @GetMapping("/evolucao-mensal")
    public EvolucaoMensalDTO obterEvolucaoMensal(@RequestParam int ano) {
        return relatorioService.obterEvolucaoMensal(ano);
    }

    @GetMapping("/posicao-patrimonial")
    public PosicaoPatrimonialDTO obterPosicaoPatrimonial() {
        return relatorioService.obterPosicaoPatrimonial();
    }
}
