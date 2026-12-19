
package br.com.financecontrol.transacao.controller;

import br.com.financecontrol.transacao.dto.TransacaoCadastroDTO;
import br.com.financecontrol.transacao.dto.TransacaoRespostaDTO;
import br.com.financecontrol.transacao.service.ITransacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final ITransacaoService transacaoService;

    public TransacaoController(ITransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @GetMapping
    public List<TransacaoRespostaDTO> listarTodas() {
        return transacaoService.listarTodas();
    }

    @GetMapping("/{id}")
    public TransacaoRespostaDTO buscarPorId(@PathVariable Long id) {
        return transacaoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<TransacaoRespostaDTO> cadastrar(
            @Valid @RequestBody TransacaoCadastroDTO dto) {

        TransacaoRespostaDTO transacaoSalva = transacaoService.salvar(dto);

        URI localizacao = URI.create(
                "/api/transacoes/" + transacaoSalva.getId()
        );

        return ResponseEntity.created(localizacao).body(transacaoSalva);
    }

    @PutMapping("/{id}")
    public TransacaoRespostaDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TransacaoCadastroDTO dto) {

        return transacaoService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        transacaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
