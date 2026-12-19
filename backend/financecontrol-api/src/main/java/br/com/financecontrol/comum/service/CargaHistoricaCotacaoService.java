
package br.com.financecontrol.comum.service;

import br.com.financecontrol.comum.client.PtaxClient;
import br.com.financecontrol.comum.dto.PtaxCotacaoDTO;
import br.com.financecontrol.comum.entity.CotacaoMoeda;
import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.comum.repository.CotacaoMoedaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CargaHistoricaCotacaoService {

    private final PtaxClient ptaxClient;
    private final CotacaoMoedaRepository repository;

    public CargaHistoricaCotacaoService(
            PtaxClient ptaxClient,
            CotacaoMoedaRepository repository) {
        this.ptaxClient = ptaxClient;
        this.repository = repository;
    }

    @Transactional
    public int carregarHistorico(
            Moeda moeda,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        if (moeda == null || moeda == Moeda.BRL) {
            throw new IllegalArgumentException("Moeda inválida.");
        }

        List<PtaxCotacaoDTO> cotacoes =
                ptaxClient.consultarCotacoesPeriodo(
                        moeda,
                        dataInicial,
                        dataFinal
                );

        int registrosSalvos = 0;

        for (PtaxCotacaoDTO item : cotacoes) {

            String tipoBoletim = item.getTipoBoletim();

            if (tipoBoletim == null
                    || (!"Fechamento".equalsIgnoreCase(tipoBoletim)
                    && !"Fechamento PTAX".equalsIgnoreCase(tipoBoletim))) {
                continue;
            }

            LocalDate dataCotacao =
                    LocalDate.parse(item.getDataHoraCotacao().substring(0, 10));

            CotacaoMoeda cotacao = repository
                    .findByMoedaAndDataCotacao(moeda, dataCotacao)
                    .orElseGet(CotacaoMoeda::new);

            cotacao.setMoeda(moeda);
            cotacao.setDataCotacao(dataCotacao);
            cotacao.setCotacaoCompra(item.getCotacaoCompra());
            cotacao.setCotacaoVenda(item.getCotacaoVenda());
            cotacao.setDataAtualizacao(LocalDateTime.now());

            repository.save(cotacao);
            registrosSalvos++;
        }

        return registrosSalvos;
    }


    @Transactional
    public int carregarHistoricoTodasMoedas(
            LocalDate dataInicial,
            LocalDate dataFinal) {

        List<Moeda> moedas = List.of(
                Moeda.USD,
                Moeda.EUR,
                Moeda.GBP,
                Moeda.CAD,
                Moeda.JPY
        );

        int totalRegistros = 0;

        for (Moeda moeda : moedas) {

            int quantidade = carregarHistorico(
                    moeda,
                    dataInicial,
                    dataFinal
            );

            totalRegistros += quantidade;
        }

        return totalRegistros;
    }

}
