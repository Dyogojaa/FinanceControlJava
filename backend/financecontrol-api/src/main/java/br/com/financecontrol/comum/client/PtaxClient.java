
package br.com.financecontrol.comum.client;

import br.com.financecontrol.comum.dto.PtaxCotacaoDTO;
import br.com.financecontrol.comum.enums.Moeda;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class PtaxClient {

    private static final String URL_BASE =
            "https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/odata";

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("MM-dd-yyyy");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PtaxClient() {
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
    }

    public List<PtaxCotacaoDTO> consultarCotacoesDia(
            Moeda moeda,
            LocalDate data) {

        if (moeda == null || moeda == Moeda.BRL) {
            throw new IllegalArgumentException(
                    "Informe uma moeda estrangeira válida."
            );
        }

        if (data == null) {
            throw new IllegalArgumentException(
                    "A data da cotação deve ser informada."
            );
        }

        String dataFormatada = data.format(FORMATO_DATA);

        String url = URL_BASE
                + "/CotacaoMoedaDia(moeda=@moeda,dataCotacao=@dataCotacao)"
                + "?@moeda='" + moeda.name() + "'"
                + "&@dataCotacao='" + dataFormatada + "'"
                + "&$format=json";

        String resposta = restClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);

        List<PtaxCotacaoDTO> cotacoes = new ArrayList<>();

        if (resposta == null || resposta.isBlank()) {
            return cotacoes;
        }

        JsonNode json = objectMapper.readTree(resposta);

        JsonNode valores = json.get("value");

        if (valores == null || !valores.isArray()) {
            return cotacoes;
        }

        for (JsonNode item : valores) {

            PtaxCotacaoDTO cotacao = objectMapper.treeToValue(
                    item,
                    PtaxCotacaoDTO.class
            );

            cotacoes.add(cotacao);
        }

        return cotacoes;
    }



    public List<PtaxCotacaoDTO> consultarCotacoesPeriodo(
            Moeda moeda,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        if (moeda == null || moeda == Moeda.BRL) {
            throw new IllegalArgumentException(
                    "Moeda inválida para consulta PTAX."
            );
        }

        if (dataInicial == null || dataFinal == null
                || dataInicial.isAfter(dataFinal)) {
            throw new IllegalArgumentException(
                    "Período de consulta inválido."
            );
        }

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("MM-dd-yyyy");

        String inicio = dataInicial.format(formato);
        String fim = dataFinal.format(formato);

        String url = URL_BASE
                + "/CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)"
                + "?@moeda='" + moeda.name() + "'"
                + "&@dataInicial='" + inicio + "'"
                + "&@dataFinalCotacao='" + fim + "'"
                + "&$top=10000"
                + "&$format=json";

        try {

            List<PtaxCotacaoDTO> cotacoes = new ArrayList<>();

            String proximaPagina = url;

            while (proximaPagina != null) {

                String resposta = restClient.get()
                        .uri(proximaPagina)
                        .retrieve()
                        .body(String.class);

                JsonNode json = objectMapper.readTree(resposta);

                JsonNode valores = json.get("value");

                if (valores != null && valores.isArray()) {

                    for (JsonNode item : valores) {

                        cotacoes.add(
                                objectMapper.treeToValue(
                                        item,
                                        PtaxCotacaoDTO.class
                                )
                        );
                    }
                }

                JsonNode nextLink = json.get("@odata.nextLink");

                if (nextLink != null && !nextLink.isNull()) {
                    proximaPagina = objectMapper.treeToValue(
                            nextLink,
                            String.class
                    );
                } else {
                    proximaPagina = null;
                }
            }

            return cotacoes;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao consultar período PTAX para " + moeda,
                    e
            );
        }
    }


}
