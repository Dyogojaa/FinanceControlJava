
package br.com.financecontrol.investimento.controller;

import br.com.financecontrol.investimento.dto.*;
import br.com.financecontrol.investimento.service.IInvestimentoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/investimentos")
public class InvestimentoController {

    private final IInvestimentoService investimentoService;

    public InvestimentoController(
            IInvestimentoService investimentoService) {
        this.investimentoService = investimentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvestimentoRespostaDTO cadastrar(
            @Valid @RequestBody InvestimentoCadastroDTO dto) {
        return investimentoService.cadastrar(dto);
    }

    @GetMapping
    public List<InvestimentoRespostaDTO> listar() {
        return investimentoService.listar();
    }

    @PostMapping("/resgates")
    @ResponseStatus(HttpStatus.CREATED)
    public ResgateRespostaDTO resgatar(
            @Valid @RequestBody ResgateCadastroDTO dto) {
        return investimentoService.resgatar(dto);
    }

    @GetMapping("/{investimentoId}/resgates")
    public List<ResgateRespostaDTO> listarResgates(
            @PathVariable Long investimentoId) {
        return investimentoService.listarResgates(investimentoId);
    }
}
