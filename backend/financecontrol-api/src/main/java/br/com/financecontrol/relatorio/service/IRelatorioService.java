package br.com.financecontrol.relatorio.service;

import br.com.financecontrol.relatorio.dto.*;

import java.time.LocalDate;

public interface IRelatorioService {
    ExtratoFinanceiroDTO obterExtrato(LocalDate dataInicio, LocalDate dataFim);
    MovimentacaoPorContaDTO obterMovimentacoesPorConta(LocalDate dataInicio, LocalDate dataFim);
    DespesasPorCategoriaDTO obterDespesasPorCategoria(LocalDate dataInicio, LocalDate dataFim);
    EvolucaoMensalDTO obterEvolucaoMensal(int ano);
    PosicaoPatrimonialDTO obterPosicaoPatrimonial();
}
