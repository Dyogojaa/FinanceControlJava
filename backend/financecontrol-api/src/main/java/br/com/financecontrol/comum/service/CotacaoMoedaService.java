
package br.com.financecontrol.comum.service;

import br.com.financecontrol.comum.client.PtaxClient;
import br.com.financecontrol.comum.dto.CotacaoMoedaRespostaDTO;
import br.com.financecontrol.comum.dto.PtaxCotacaoDTO;
import br.com.financecontrol.comum.entity.CotacaoMoeda;
import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.comum.exception.RegraNegocioException;
import br.com.financecontrol.comum.repository.CotacaoMoedaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CotacaoMoedaService implements ICotacaoMoedaService {

    private final CotacaoMoedaRepository repository;
    private final PtaxClient ptaxClient;

    public CotacaoMoedaService(
            CotacaoMoedaRepository repository,
            PtaxClient ptaxClient) {
        this.repository = repository;
        this.ptaxClient = ptaxClient;
    }

    @Override
    public CotacaoMoedaRespostaDTO obterUltimaCotacao(Moeda moeda) {

        validarMoeda(moeda);

        if (moeda == Moeda.BRL) {
            return criarCotacaoReal();
        }

        CotacaoMoeda cotacao = repository
                .findFirstByMoedaOrderByDataCotacaoDesc(moeda)
                .orElseThrow(() -> new RegraNegocioException(
                        "Nenhuma cotação encontrada para " + moeda
                ));

        return converterParaDTO(cotacao);
    }


    @Override
    public CotacaoMoedaRespostaDTO obterCotacaoPorData(
            Moeda moeda,
            LocalDate data) {

        validarMoeda(moeda);

        if (data == null) {
            throw new RegraNegocioException(
                    "A data da cotação deve ser informada."
            );
        }

        if (moeda == Moeda.BRL) {
            return criarCotacaoReal();
        }

        CotacaoMoeda cotacao = repository
                .findFirstByMoedaAndDataCotacaoLessThanEqualOrderByDataCotacaoDesc(
                        moeda,
                        data
                )
                .orElseThrow(() -> new RegraNegocioException(
                        "Nenhuma cotação encontrada para " + moeda
                                + " até a data " + data
                ));

        return converterParaDTO(cotacao);
    }


    @Override
    public List<CotacaoMoedaRespostaDTO> obterHistorico(Moeda moeda) {

        validarMoeda(moeda);

        if (moeda == Moeda.BRL) {
            return List.of(criarCotacaoReal());
        }

        return repository
                .findByMoedaOrderByDataCotacaoDesc(moeda)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Override
    @Transactional
    public CotacaoMoedaRespostaDTO atualizarCotacao(
            Moeda moeda,
            LocalDate data) {

        validarMoeda(moeda);

        if (data == null) {
            throw new RegraNegocioException(
                    "A data da cotação deve ser informada."
            );
        }

        if (moeda == Moeda.BRL) {
            return criarCotacaoReal();
        }

        List<PtaxCotacaoDTO> cotacoes =
                ptaxClient.consultarCotacoesDia(moeda, data);

        PtaxCotacaoDTO fechamento = cotacoes.stream()
                .filter(c -> "Fechamento PTAX".equalsIgnoreCase(
                        c.getTipoBoletim()
                ))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "Cotação de fechamento PTAX não encontrada para "
                                + moeda + " na data " + data
                ));

        CotacaoMoeda cotacao = repository
                .findByMoedaAndDataCotacao(moeda, data)
                .orElseGet(CotacaoMoeda::new);

        cotacao.setMoeda(moeda);
        cotacao.setDataCotacao(data);
        cotacao.setCotacaoCompra(fechamento.getCotacaoCompra());
        cotacao.setCotacaoVenda(fechamento.getCotacaoVenda());
        cotacao.setDataAtualizacao(LocalDateTime.now());

        CotacaoMoeda cotacaoSalva = repository.save(cotacao);

        return converterParaDTO(cotacaoSalva);
    }

    private void validarMoeda(Moeda moeda) {
        if (moeda == null) {
            throw new RegraNegocioException(
                    "A moeda deve ser informada."
            );
        }
    }

    private CotacaoMoedaRespostaDTO converterParaDTO(
            CotacaoMoeda cotacao) {

        return new CotacaoMoedaRespostaDTO(
                cotacao.getId(),
                cotacao.getMoeda(),
                cotacao.getMoeda().getDescricao(),
                cotacao.getMoeda().getSimbolo(),
                cotacao.getDataCotacao(),
                cotacao.getCotacaoCompra(),
                cotacao.getCotacaoVenda(),
                cotacao.getDataAtualizacao()
        );
    }

    private CotacaoMoedaRespostaDTO criarCotacaoReal() {

        return new CotacaoMoedaRespostaDTO(
                null,
                Moeda.BRL,
                Moeda.BRL.getDescricao(),
                Moeda.BRL.getSimbolo(),
                LocalDate.now(),
                BigDecimal.ONE,
                BigDecimal.ONE,
                LocalDateTime.now()
        );
    }
}
