
package br.com.financecontrol.conta.controller;

import br.com.financecontrol.conta.dto.ContaCadastroDTO;
import br.com.financecontrol.conta.dto.ContaRespostaDTO;
import br.com.financecontrol.conta.service.IContaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final IContaService contaService;

    public ContaController(IContaService contaService) {
        this.contaService = contaService;
    }

    @GetMapping
    public List<ContaRespostaDTO> listarTodas() {
        return contaService.listarTodas();
    }

    @GetMapping("/{id}")
    public ContaRespostaDTO buscarPorId(@PathVariable Long id) {
        return contaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ContaRespostaDTO> cadastrar(
            @Valid @RequestBody ContaCadastroDTO dto) {

        ContaRespostaDTO contaSalva = contaService.salvar(dto);

        URI localizacao = URI.create("/api/contas/" + contaSalva.getId());

        return ResponseEntity.created(localizacao).body(contaSalva);
    }

    @PutMapping("/{id}")
    public ContaRespostaDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ContaCadastroDTO dto) {

        return contaService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        contaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
