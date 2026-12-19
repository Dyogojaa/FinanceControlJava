
package br.com.financecontrol.categoria.controller;

import br.com.financecontrol.categoria.dto.CategoriaCadastroDTO;
import br.com.financecontrol.categoria.dto.CategoriaRespostaDTO;
import br.com.financecontrol.categoria.service.ICategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final ICategoriaService categoriaService;

    public CategoriaController(ICategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaRespostaDTO> listarTodas() {
        return categoriaService.listarTodas();
    }

    @GetMapping("/{id}")
    public CategoriaRespostaDTO buscarPorId(@PathVariable Long id) {
        return categoriaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<CategoriaRespostaDTO> cadastrar(
            @Valid @RequestBody CategoriaCadastroDTO dto) {

        CategoriaRespostaDTO categoriaSalva = categoriaService.salvar(dto);

        URI localizacao = URI.create(
                "/api/categorias/" + categoriaSalva.getId()
        );

        return ResponseEntity.created(localizacao).body(categoriaSalva);
    }

    @PutMapping("/{id}")
    public CategoriaRespostaDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaCadastroDTO dto) {

        return categoriaService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        categoriaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
