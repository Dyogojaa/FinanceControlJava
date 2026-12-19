
package br.com.financecontrol.cartao.service;

import br.com.financecontrol.cartao.dto.*;
import br.com.financecontrol.cartao.entity.CartaoCredito;
import br.com.financecontrol.cartao.entity.CompraCartao;
import br.com.financecontrol.cartao.entity.FaturaCartao;
import br.com.financecontrol.cartao.entity.PagamentoFatura;
import br.com.financecontrol.cartao.entity.ParcelaCompra;
import br.com.financecontrol.cartao.entity.StatusFatura;
import br.com.financecontrol.cartao.entity.StatusParcela;
import br.com.financecontrol.cartao.repository.CartaoCreditoRepository;
import br.com.financecontrol.cartao.repository.CompraCartaoRepository;
import br.com.financecontrol.cartao.repository.FaturaCartaoRepository;
import br.com.financecontrol.cartao.repository.PagamentoFaturaRepository;
import br.com.financecontrol.cartao.repository.ParcelaCompraRepository;
import br.com.financecontrol.categoria.entity.Categoria;
import br.com.financecontrol.categoria.repository.CategoriaRepository;
import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.usuario.entity.Usuario;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class CartaoCreditoService {

 private final CartaoCreditoRepository cartaoRepo;
 private final CompraCartaoRepository compraRepo;
 private final FaturaCartaoRepository faturaRepo;
 private final ParcelaCompraRepository parcelaRepo;
 private final PagamentoFaturaRepository pagamentoRepo;
 private final ContaRepository contaRepo;
 private final CategoriaRepository categoriaRepo;
 private final UsuarioAutenticadoService usuarioAutenticadoService;

 public CartaoCreditoService(
         CartaoCreditoRepository cartaoRepo,
         CompraCartaoRepository compraRepo,
         FaturaCartaoRepository faturaRepo,
         ParcelaCompraRepository parcelaRepo,
         PagamentoFaturaRepository pagamentoRepo,
         ContaRepository contaRepo,
         CategoriaRepository categoriaRepo,
         UsuarioAutenticadoService usuarioAutenticadoService) {

  this.cartaoRepo = cartaoRepo;
  this.compraRepo = compraRepo;
  this.faturaRepo = faturaRepo;
  this.parcelaRepo = parcelaRepo;
  this.pagamentoRepo = pagamentoRepo;
  this.contaRepo = contaRepo;
  this.categoriaRepo = categoriaRepo;
  this.usuarioAutenticadoService = usuarioAutenticadoService;
 }

 // =========================================================
 // CARTÕES
 // =========================================================

 @Transactional
 public CartaoCreditoRespostaDTO cadastrarCartao(
         CartaoCreditoCadastroDTO dto) {

  Long usuarioId = usuarioAutenticadoService.obterUsuario().getId();

  Conta conta = contaRepo.findByIdAndUsuario_Id(dto.getContaPagamentoId(), usuarioId)
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Conta de pagamento não encontrada."
                  )
          );

  CartaoCredito cartao = new CartaoCredito();

  cartao.setNome(dto.getNome());
  cartao.setBanco(dto.getBanco());
  cartao.setBandeira(dto.getBandeira());
  cartao.setUltimosQuatroDigitos(dto.getUltimosQuatroDigitos());
  cartao.setLimite(dto.getLimite());
  cartao.setDiaFechamento(dto.getDiaFechamento());
  cartao.setDiaVencimento(dto.getDiaVencimento());
  cartao.setContaPagamento(conta);

  return paraDTO(cartaoRepo.save(cartao));
 }

 public List<CartaoCreditoRespostaDTO> listarCartoes() {

  Long usuarioId = usuarioAutenticadoService.obterUsuario().getId();

  return cartaoRepo.findAllByContaPagamento_Usuario_IdOrderByIdAsc(usuarioId)
          .stream()
          .map(this::paraDTO)
          .toList();
 }

 public CartaoCreditoRespostaDTO buscarCartao(Long id) {

  return paraDTO(buscarCartaoEntidade(id));
 }

 // =========================================================
 // COMPRAS
 // =========================================================

 @Transactional
 public CompraCartaoRespostaDTO registrarCompra(
         CompraCartaoCadastroDTO dto) {

  CartaoCredito cartao =
          buscarCartaoEntidade(dto.getCartaoId());

  if (!Boolean.TRUE.equals(cartao.getAtivo())) {
   throw new IllegalArgumentException(
           "Cartão inativo não pode receber compras."
   );
  }

  Long usuarioId = usuarioAutenticadoService.obterUsuario().getId();

  Categoria categoria = categoriaRepo
          .findByIdAndUsuario_Id(dto.getCategoriaId(), usuarioId)
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Categoria não encontrada."
                  )
          );

  if (!Boolean.TRUE.equals(categoria.getAtiva())) {
   throw new IllegalArgumentException(
           "Categoria inativa."
   );
  }

  BigDecimal limiteUtilizado = calcularLimiteUtilizado(cartao.getId());

  BigDecimal limiteDisponivel = cartao.getLimite()
          .subtract(limiteUtilizado);

  if (dto.getValorTotal().compareTo(limiteDisponivel) > 0) {
   throw new IllegalArgumentException(
           "Limite insuficiente. Limite disponível: R$ "
                   + limiteDisponivel.max(BigDecimal.ZERO)
   );
  }

  CompraCartao compra = new CompraCartao();

  compra.setDescricao(dto.getDescricao());
  compra.setValorTotal(dto.getValorTotal());
  compra.setDataCompra(dto.getDataCompra());
  compra.setQuantidadeParcelas(dto.getQuantidadeParcelas());
  compra.setCartao(cartao);
  compra.setCategoria(categoria);

  compra = compraRepo.save(compra);

  BigDecimal parcelaBase = dto.getValorTotal()
          .divide(
                  BigDecimal.valueOf(dto.getQuantidadeParcelas()),
                  2,
                  RoundingMode.DOWN
          );

  BigDecimal acumulado = BigDecimal.ZERO;

  LocalDate referenciaInicial = calcularMesFatura(
          dto.getDataCompra(),
          cartao.getDiaFechamento()
  );

  LocalDate ultimaReferencia = null;

  for (int i = 1; i <= dto.getQuantidadeParcelas(); i++) {

   BigDecimal valorParcela;

   if (i == dto.getQuantidadeParcelas()) {
    valorParcela = dto.getValorTotal().subtract(acumulado);
   } else {
    valorParcela = parcelaBase;
   }

   acumulado = acumulado.add(valorParcela);

   LocalDate referencia;

   if (ultimaReferencia == null) {
    referencia = referenciaInicial;
   } else {
    referencia = ultimaReferencia.plusMonths(1);
   }

   FaturaCartao fatura = obterProximaFaturaAberta(
           cartao,
           referencia
   );

   ultimaReferencia = fatura.getMesReferencia();

   ParcelaCompra parcela = new ParcelaCompra();

   parcela.setCompra(compra);
   parcela.setFatura(fatura);
   parcela.setNumeroParcela(i);
   parcela.setValor(valorParcela);
   parcela.setDataVencimento(fatura.getDataVencimento());
   parcela.setStatus(StatusParcela.PENDENTE);

   parcelaRepo.save(parcela);

   fatura.setValorTotal(
           fatura.getValorTotal().add(valorParcela)
   );

   fatura.getParcelas().add(parcela);

   faturaRepo.save(fatura);
  }

  return paraDTO(compra);
 }

 public List<CompraCartaoRespostaDTO> listarCompras(
         Long cartaoId) {

  buscarCartaoEntidade(cartaoId);

  return compraRepo
          .findByCartaoIdOrderByDataCompraDesc(cartaoId)
          .stream()
          .map(this::paraDTO)
          .toList();
 }

 // =========================================================
 // FATURAS
 // =========================================================

 public List<FaturaRespostaDTO> listarFaturas(Long cartaoId) {

  buscarCartaoEntidade(cartaoId);

  return faturaRepo
          .findByCartaoIdOrderByMesReferenciaDesc(cartaoId)
          .stream()
          .map(this::paraDTO)
          .toList();
 }

 @Transactional
 public FaturaRespostaDTO fecharFatura(
         Long cartaoId,
         LocalDate mes) {

  buscarCartaoEntidade(cartaoId);

  FaturaCartao fatura = faturaRepo
          .findByCartaoIdAndMesReferencia(
                  cartaoId,
                  mes.withDayOfMonth(1)
          )
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Fatura não encontrada."
                  )
          );

  if (fatura.getStatus() != StatusFatura.ABERTA) {
   throw new IllegalArgumentException(
           "Somente faturas abertas podem ser fechadas."
   );
  }

  fatura.setStatus(StatusFatura.FECHADA);

  return paraDTO(faturaRepo.save(fatura));
 }

 // =========================================================
 // PAGAMENTO DE FATURAS
 // =========================================================


 @Transactional
 public FaturaRespostaDTO pagarFatura(
         Long faturaId,
         PagamentoFaturaDTO dto) {

  Long usuarioId = usuarioAutenticadoService.obterUsuario().getId();

  FaturaCartao fatura = faturaRepo.findByIdAndCartao_ContaPagamento_Usuario_Id(faturaId, usuarioId)
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Fatura não encontrada."
                  )
          );

  if (fatura.getStatus() == StatusFatura.PAGA) {
   throw new IllegalArgumentException(
           "Esta fatura já está paga."
   );
  }

  BigDecimal valorAberto = fatura.getValorTotal()
          .subtract(fatura.getValorPago());

  // O pagamento deve quitar a fatura integralmente.
  if (dto.getValor().compareTo(valorAberto) != 0) {
   throw new IllegalArgumentException(
           "O pagamento deve corresponder ao valor total em aberto da fatura: R$ "
                   + valorAberto
   );
  }

  Long contaId = dto.getContaId() != null
          ? dto.getContaId()
          : fatura.getCartao().getContaPagamento().getId();

  Conta conta = contaRepo.findByIdAndUsuario_Id(contaId, usuarioId)
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Conta de pagamento não encontrada."
                  )
          );

  if (conta.getMoeda() != Moeda.BRL) {
   throw new IllegalArgumentException(
           "O pagamento da fatura deve ser feito por uma conta em BRL."
   );
  }

  if (conta.getSaldo().compareTo(dto.getValor()) < 0) {
   throw new IllegalArgumentException(
           "Saldo insuficiente na conta para pagar a fatura."
   );
  }

  // Debita o valor da conta.
  conta.setSaldo(
          conta.getSaldo().subtract(dto.getValor())
  );

  contaRepo.save(conta);

  // Registra o pagamento.
  PagamentoFatura pagamento = new PagamentoFatura();

  pagamento.setFatura(fatura);
  pagamento.setConta(conta);
  pagamento.setValor(dto.getValor());
  pagamento.setDataPagamento(dto.getDataPagamento());

  pagamentoRepo.save(pagamento);

  // Atualiza a fatura.
  fatura.setValorPago(fatura.getValorTotal());
  fatura.setStatus(StatusFatura.PAGA);

  // Atualiza todas as parcelas vinculadas à fatura.
  fatura.getParcelas().forEach(parcela ->
          parcela.setStatus(StatusParcela.PAGA)
  );

  return paraDTO(faturaRepo.save(fatura));
 }


 // =========================================================
 // MÉTODOS AUXILIARES
 // =========================================================

 private CartaoCredito buscarCartaoEntidade(Long id) {

  Long usuarioId = usuarioAutenticadoService.obterUsuario().getId();

  return cartaoRepo.findByIdAndContaPagamento_Usuario_Id(id, usuarioId)
          .orElseThrow(() ->
                  new IllegalArgumentException(
                          "Cartão não encontrado: " + id
                  )
          );
 }

 private FaturaCartao obterOuCriarFatura(
         CartaoCredito cartao,
         LocalDate mes) {

  return faturaRepo.findByCartaoIdAndMesReferencia(
          cartao.getId(),
          mes
  ).orElseGet(() -> {

   FaturaCartao fatura = new FaturaCartao();

   fatura.setCartao(cartao);
   fatura.setMesReferencia(mes);

   fatura.setDataFechamento(
           dataDoMes(mes, cartao.getDiaFechamento())
   );

   LocalDate vencimento = dataDoMes(
           mes,
           cartao.getDiaVencimento()
   );

   if (!vencimento.isAfter(fatura.getDataFechamento())) {
    vencimento = dataDoMes(
            mes.plusMonths(1),
            cartao.getDiaVencimento()
    );
   }

   fatura.setDataVencimento(vencimento);
   fatura.setValorTotal(BigDecimal.ZERO);
   fatura.setValorPago(BigDecimal.ZERO);
   fatura.setStatus(StatusFatura.ABERTA);

   return faturaRepo.save(fatura);
  });
 }

 /**
  * Obtém a próxima fatura que ainda aceita compras.
  *
  * Faturas FECHADAS, PARCIAIS ou PAGAS não recebem
  * novas parcelas. Nesse caso, procura o próximo mês.
  */
 private FaturaCartao obterProximaFaturaAberta(
         CartaoCredito cartao,
         LocalDate mesReferencia) {

  LocalDate referencia = mesReferencia.withDayOfMonth(1);

  while (true) {

   var faturaExistente = faturaRepo
           .findByCartaoIdAndMesReferencia(
                   cartao.getId(),
                   referencia
           );

   if (faturaExistente.isEmpty()) {
    return obterOuCriarFatura(cartao, referencia);
   }

   FaturaCartao fatura = faturaExistente.get();

   if (fatura.getStatus() == StatusFatura.ABERTA) {
    return fatura;
   }

   referencia = referencia.plusMonths(1);
  }
 }

 private LocalDate calcularMesFatura(
         LocalDate dataCompra,
         Integer diaFechamento) {

  if (dataCompra.getDayOfMonth() <= diaFechamento) {
   return dataCompra.withDayOfMonth(1);
  }

  return dataCompra.plusMonths(1).withDayOfMonth(1);
 }

 private LocalDate dataDoMes(
         LocalDate mes,
         int dia) {

  YearMonth yearMonth = YearMonth.from(mes);

  return yearMonth.atDay(
          Math.min(dia, yearMonth.lengthOfMonth())
  );
 }

 // =========================================================
 // MAPPERS
 // =========================================================


 private CartaoCreditoRespostaDTO paraDTO(
         CartaoCredito cartao) {

  BigDecimal limiteUtilizado =
          calcularLimiteUtilizado(cartao.getId());

  BigDecimal limiteDisponivel = cartao.getLimite()
          .subtract(limiteUtilizado)
          .max(BigDecimal.ZERO);

  return new CartaoCreditoRespostaDTO(
          cartao.getId(),
          cartao.getNome(),
          cartao.getBanco(),
          cartao.getBandeira(),
          cartao.getUltimosQuatroDigitos(),
          cartao.getLimite(),
          limiteUtilizado,
          limiteDisponivel,
          cartao.getDiaFechamento(),
          cartao.getDiaVencimento(),
          cartao.getAtivo(),
          cartao.getContaPagamento().getId()
  );
 }


 private CompraCartaoRespostaDTO paraDTO(
         CompraCartao compra) {

  return new CompraCartaoRespostaDTO(
          compra.getId(),
          compra.getDescricao(),
          compra.getValorTotal(),
          compra.getDataCompra(),
          compra.getQuantidadeParcelas(),
          compra.getCartao().getId(),
          compra.getCategoria().getId()
  );
 }

 private FaturaRespostaDTO paraDTO(
         FaturaCartao fatura) {

  return new FaturaRespostaDTO(
          fatura.getId(),
          fatura.getCartao().getId(),
          fatura.getMesReferencia(),
          fatura.getDataFechamento(),
          fatura.getDataVencimento(),
          fatura.getValorTotal(),
          fatura.getValorPago(),
          fatura.getStatus()
  );
 }

 /**
  * Calcula o limite comprometido considerando todas as faturas
  * do cartão, inclusive parcelas futuras.
  */
 private BigDecimal calcularLimiteUtilizado(Long cartaoId) {

  return faturaRepo
          .findByCartaoIdOrderByMesReferenciaDesc(cartaoId)
          .stream()
          .map(fatura -> fatura.getValorTotal()
                  .subtract(fatura.getValorPago()))
          .filter(valor -> valor.compareTo(BigDecimal.ZERO) > 0)
          .reduce(BigDecimal.ZERO, BigDecimal::add);
 }

 /**
  * Calcula o limite disponível para novas compras.
  */
 private BigDecimal calcularLimiteDisponivel(CartaoCredito cartao) {

  BigDecimal limiteUtilizado =
          calcularLimiteUtilizado(cartao.getId());

  return cartao.getLimite()
          .subtract(limiteUtilizado)
          .max(BigDecimal.ZERO);
 }


 @Transactional
 public ExtratoCartaoDTO gerarExtrato(Long cartaoId) {

  CartaoCredito cartao = buscarCartaoEntidade(cartaoId);

  BigDecimal limiteUtilizado =
          calcularLimiteUtilizado(cartaoId);

  BigDecimal limiteDisponivel = cartao.getLimite()
          .subtract(limiteUtilizado)
          .max(BigDecimal.ZERO);

  List<ExtratoCartaoDTO.CompraExtratoDTO> compras =
          compraRepo.findByCartaoIdOrderByDataCompraDesc(cartaoId)
                  .stream()
                  .map(compra ->
                          new ExtratoCartaoDTO.CompraExtratoDTO(
                                  compra.getId(),
                                  compra.getDescricao(),
                                  compra.getValorTotal(),
                                  compra.getDataCompra(),
                                  compra.getQuantidadeParcelas(),
                                  compra.getCategoria().getId()
                          )
                  )
                  .toList();

  List<ExtratoCartaoDTO.FaturaExtratoDTO> faturas =
          faturaRepo.findByCartaoIdOrderByMesReferenciaDesc(cartaoId)
                  .stream()
                  .map(fatura -> {

                   BigDecimal valorAberto =
                           fatura.getValorTotal()
                                   .subtract(fatura.getValorPago())
                                   .max(BigDecimal.ZERO);

                   List<ExtratoCartaoDTO.ParcelaExtratoDTO> parcelas =
                           fatura.getParcelas().stream()
                                   .map(parcela ->
                                           new ExtratoCartaoDTO.ParcelaExtratoDTO(
                                                   parcela.getCompra().getDescricao(),
                                                   parcela.getNumeroParcela(),
                                                   parcela.getCompra().getQuantidadeParcelas(),
                                                   parcela.getValor(),
                                                   parcela.getDataVencimento(),
                                                   parcela.getStatus().name()
                                           )
                                   )
                                   .toList();

                   return new ExtratoCartaoDTO.FaturaExtratoDTO(
                           fatura.getId(),
                           fatura.getMesReferencia(),
                           fatura.getDataVencimento(),
                           fatura.getValorTotal(),
                           fatura.getValorPago(),
                           valorAberto,
                           fatura.getStatus().name(),
                           parcelas
                   );
                  })
                  .toList();

  return new ExtratoCartaoDTO(
          cartao.getId(),
          cartao.getNome(),
          cartao.getLimite(),
          limiteUtilizado,
          limiteDisponivel,
          compras,
          faturas
  );
 }

}
