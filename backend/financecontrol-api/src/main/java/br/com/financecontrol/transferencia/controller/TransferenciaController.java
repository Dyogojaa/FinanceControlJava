
package br.com.financecontrol.transferencia.controller;

import br.com.financecontrol.transferencia.dto.TransferenciaCadastroDTO;
import br.com.financecontrol.transferencia.dto.TransferenciaRespostaDTO;
import br.com.financecontrol.transferencia.service.ITransferenciaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transferencias")
public class TransferenciaController {

    private final ITransferenciaService transferenciaService;

    public TransferenciaController(
            ITransferenciaService transferenciaService) {

        this.transferenciaService = transferenciaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferenciaRespostaDTO cadastrar(
            @Valid @RequestBody TransferenciaCadastroDTO dto) {

        return transferenciaService.cadastrar(dto);
    }

    @GetMapping
    public List<TransferenciaRespostaDTO> listar() {

        return transferenciaService.listar();
    }
}
