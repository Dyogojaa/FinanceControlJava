
package br.com.financecontrol.comum.service;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.comum.exception.RegraNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
public class AtualizacaoCotacaoAgendada {

    private static final Logger logger =
            LoggerFactory.getLogger(AtualizacaoCotacaoAgendada.class);

    private static final ZoneId FUSO_HORARIO =
            ZoneId.of("America/Sao_Paulo");

    private final ICotacaoMoedaService cotacaoMoedaService;

    public AtualizacaoCotacaoAgendada(
            ICotacaoMoedaService cotacaoMoedaService) {
        this.cotacaoMoedaService = cotacaoMoedaService;
    }

    @Scheduled(
            cron = "0 0 18,18,19 * * MON-FRI",
            zone = "America/Sao_Paulo"
    )
    public void atualizarCotacoesDiarias() {

        LocalDate hoje = LocalDate.now(FUSO_HORARIO);

        List<Moeda> moedas = List.of(
                Moeda.USD,
                Moeda.EUR,
                Moeda.GBP,
                Moeda.CAD,
                Moeda.JPY
        );

        logger.info(
                "Iniciando atualização das cotações PTAX: {}",
                hoje
        );

        for (Moeda moeda : moedas) {

            try {
                var cotacao =
                        cotacaoMoedaService.atualizarCotacao(moeda, hoje);

                logger.info(
                        "Cotação {} atualizada. Compra: {}, Venda: {}",
                        moeda,
                        cotacao.getCotacaoCompra(),
                        cotacao.getCotacaoVenda()
                );

            } catch (RegraNegocioException e) {

                logger.info(
                        "Fechamento PTAX ainda indisponível para {} em {}.",
                        moeda,
                        hoje
                );

            } catch (Exception e) {

                logger.error(
                        "Falha ao consultar PTAX para {} em {}: {}",
                        moeda,
                        hoje,
                        e.getMessage(),
                        e
                );
            }
        }

        logger.info(
                "Finalizada tentativa de atualização das cotações PTAX."
        );
    }
}
