
package br.com.financecontrol.comum.controller;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.comum.exception.RegraNegocioException;
import br.com.financecontrol.comum.service.CargaHistoricaCotacaoService;
import br.com.financecontrol.comum.service.ICotacaoMoedaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cotacoes")
public class CotacaoMoedaController {

    private final CargaHistoricaCotacaoService cargaHistoricaService;
    private final ICotacaoMoedaService cotacaoMoedaService;

    public CotacaoMoedaController(
            CargaHistoricaCotacaoService cargaHistoricaService,
            ICotacaoMoedaService cotacaoMoedaService) {

        this.cargaHistoricaService = cargaHistoricaService;
        this.cotacaoMoedaService = cotacaoMoedaService;
    }

    @PostMapping("/historico")
    public ResponseEntity<Map<String, Object>> carregarHistorico(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicial,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFinal) {

        if (dataInicial.isAfter(dataFinal)) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "mensagem",
                            "A data inicial não pode ser posterior à data final."
                    )
            );
        }

        int total = cargaHistoricaService.carregarHistoricoTodasMoedas(
                dataInicial,
                dataFinal
        );

        return ResponseEntity.ok(
                Map.of(
                        "mensagem", "Carga histórica concluída.",
                        "dataInicial", dataInicial,
                        "dataFinal", dataFinal,
                        "totalRegistrosProcessados", total
                )
        );
    }

    @PostMapping("/atualizar")
    public ResponseEntity<Map<String, Object>> atualizarCotacoes() {

        LocalDate hoje = LocalDate.now(
                ZoneId.of("America/Sao_Paulo")
        );

        List<Moeda> moedas = List.of(
                Moeda.USD,
                Moeda.EUR,
                Moeda.GBP,
                Moeda.CAD,
                Moeda.JPY
        );

        List<Map<String, Object>> resultados = new ArrayList<>();

        int sucessos = 0;
        int falhas = 0;

        for (Moeda moeda : moedas) {

            try {
                var cotacao = cotacaoMoedaService.atualizarCotacao(
                        moeda,
                        hoje
                );

                resultados.add(Map.of(
                        "moeda", moeda.name(),
                        "status", "ATUALIZADA",
                        "dataCotacao", cotacao.getDataCotacao(),
                        "cotacaoCompra", cotacao.getCotacaoCompra(),
                        "cotacaoVenda", cotacao.getCotacaoVenda()
                ));

                sucessos++;

            } catch (RegraNegocioException e) {

                resultados.add(Map.of(
                        "moeda", moeda.name(),
                        "status", "SEM_COTACAO",
                        "mensagem", e.getMessage()
                ));

                falhas++;

            } catch (Exception e) {

                resultados.add(Map.of(
                        "moeda", moeda.name(),
                        "status", "ERRO",
                        "mensagem", e.getMessage() != null
                                ? e.getMessage()
                                : "Erro inesperado"
                ));

                falhas++;
            }
        }

        return ResponseEntity.ok(
                Map.of(
                        "dataConsulta", hoje,
                        "totalMoedas", moedas.size(),
                        "atualizadas", sucessos,
                        "falhas", falhas,
                        "resultados", resultados
                )
        );
    }
}
