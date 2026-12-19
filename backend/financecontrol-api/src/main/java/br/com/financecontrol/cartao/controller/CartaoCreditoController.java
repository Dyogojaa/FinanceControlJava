package br.com.financecontrol.cartao.controller;

import br.com.financecontrol.cartao.dto.*; import br.com.financecontrol.cartao.service.CartaoCreditoService;
import jakarta.validation.Valid; import org.springframework.format.annotation.DateTimeFormat; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import java.time.LocalDate; import java.util.List;

@RestController
@RequestMapping("/api/cartoes")
public class CartaoCreditoController {
 private final CartaoCreditoService service;
 public CartaoCreditoController(CartaoCreditoService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public CartaoCreditoRespostaDTO cadastrar(@Valid @RequestBody CartaoCreditoCadastroDTO dto){return service.cadastrarCartao(dto);}
 @GetMapping public List<CartaoCreditoRespostaDTO> listar(){return service.listarCartoes();}
 @GetMapping("/{id}") public CartaoCreditoRespostaDTO buscar(@PathVariable Long id){return service.buscarCartao(id);}
 @PostMapping("/compras") @ResponseStatus(HttpStatus.CREATED) public CompraCartaoRespostaDTO comprar(@Valid @RequestBody CompraCartaoCadastroDTO dto){return service.registrarCompra(dto);}
 @GetMapping("/{cartaoId}/compras") public List<CompraCartaoRespostaDTO> compras(@PathVariable Long cartaoId){return service.listarCompras(cartaoId);}
 @GetMapping("/{cartaoId}/faturas") public List<FaturaRespostaDTO> faturas(@PathVariable Long cartaoId){return service.listarFaturas(cartaoId);}
 @PostMapping("/{cartaoId}/faturas/{mes}/fechar") public FaturaRespostaDTO fechar(@PathVariable Long cartaoId,@PathVariable @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate mes){return service.fecharFatura(cartaoId,mes);}
 @PostMapping("/faturas/{faturaId}/pagamentos") public FaturaRespostaDTO pagar(@PathVariable Long faturaId,@Valid @RequestBody PagamentoFaturaDTO dto){return service.pagarFatura(faturaId,dto);}

 @GetMapping("/{cartaoId}/extrato")
 public ExtratoCartaoDTO extrato(
         @PathVariable Long cartaoId) {

  return service.gerarExtrato(cartaoId);
 }

}
