
package br.com.financecontrol.transacao.service;

import br.com.financecontrol.transacao.dto.TransacaoCadastroDTO;
import br.com.financecontrol.transacao.dto.TransacaoMapper;
import br.com.financecontrol.transacao.dto.TransacaoRespostaDTO;
import br.com.financecontrol.categoria.entity.Categoria;
import br.com.financecontrol.conta.entity.Conta;
import br.com.financecontrol.categoria.entity.TipoCategoria;
import br.com.financecontrol.transacao.entity.TipoTransacao;
import br.com.financecontrol.transacao.entity.Transacao;
import br.com.financecontrol.exception.CategoriaNaoEncontradaException;
import br.com.financecontrol.exception.ContaNaoEncontradaException;
import br.com.financecontrol.exception.TransacaoNaoEncontradaException;
import br.com.financecontrol.categoria.repository.CategoriaRepository;
import br.com.financecontrol.conta.repository.ContaRepository;
import br.com.financecontrol.transacao.repository.TransacaoRepository;
import br.com.financecontrol.usuario.service.UsuarioAutenticadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransacaoService implements ITransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final ContaRepository contaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public TransacaoService(
            TransacaoRepository transacaoRepository,
            ContaRepository contaRepository,
            CategoriaRepository categoriaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.transacaoRepository = transacaoRepository;
        this.contaRepository = contaRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransacaoRespostaDTO> listarTodas() {
        return transacaoRepository.findAllByContaUsuarioId(usuarioAutenticadoService.obterUsuario().getId())
                .stream()
                .map(TransacaoMapper::paraResposta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TransacaoRespostaDTO buscarPorId(Long id) {

        Transacao transacao = buscarTransacaoDoUsuario(id);

        return TransacaoMapper.paraResposta(transacao);
    }

    @Override
    @Transactional
    public TransacaoRespostaDTO salvar(TransacaoCadastroDTO dto) {

        validarValor(dto.getValor());

        Conta conta = buscarConta(dto.getContaId());
        Categoria categoria = buscarCategoria(dto.getCategoriaId());

        validarContaAtiva(conta);
        validarCategoria(dto.getTipoTransacao(), categoria);

        Transacao transacao = new Transacao();

        transacao.setDescricao(dto.getDescricao());
        transacao.setValor(dto.getValor());
        transacao.setData(dto.getData());
        transacao.setTipoTransacao(dto.getTipoTransacao());
        transacao.setConta(conta);
        transacao.setCategoria(categoria);

        atualizarSaldo(conta, dto.getTipoTransacao(), dto.getValor());

        Transacao transacaoSalva = transacaoRepository.save(transacao);

        contaRepository.save(conta);

        return TransacaoMapper.paraResposta(transacaoSalva);
    }

    @Override
    @Transactional
    public TransacaoRespostaDTO atualizar(
            Long id,
            TransacaoCadastroDTO dto) {

        validarValor(dto.getValor());

        Transacao transacao = buscarTransacaoDoUsuario(id);

        Conta contaAnterior = transacao.getConta();

        Conta novaConta = buscarConta(dto.getContaId());
        Categoria novaCategoria = buscarCategoria(dto.getCategoriaId());

        validarContaAtiva(novaConta);
        validarCategoria(dto.getTipoTransacao(), novaCategoria);

        BigDecimal saldoAnteriorFinal = calcularSaldoAposReversao(
                contaAnterior.getSaldo(),
                transacao.getTipoTransacao(),
                transacao.getValor()
        );

        BigDecimal saldoNovoFinal;

        if (contaAnterior.getId().equals(novaConta.getId())) {

            saldoNovoFinal = calcularSaldoAposMovimentacao(
                    saldoAnteriorFinal,
                    dto.getTipoTransacao(),
                    dto.getValor()
            );

            validarSaldoNaoNegativo(saldoNovoFinal);

            contaAnterior.setSaldo(saldoNovoFinal);

        } else {

            saldoNovoFinal = calcularSaldoAposMovimentacao(
                    novaConta.getSaldo(),
                    dto.getTipoTransacao(),
                    dto.getValor()
            );

            validarSaldoNaoNegativo(saldoAnteriorFinal);
            validarSaldoNaoNegativo(saldoNovoFinal);

            contaAnterior.setSaldo(saldoAnteriorFinal);
            novaConta.setSaldo(saldoNovoFinal);
        }

        transacao.setDescricao(dto.getDescricao());
        transacao.setValor(dto.getValor());
        transacao.setData(dto.getData());
        transacao.setTipoTransacao(dto.getTipoTransacao());
        transacao.setConta(novaConta);
        transacao.setCategoria(novaCategoria);

        Transacao transacaoAtualizada =
                transacaoRepository.save(transacao);

        contaRepository.save(contaAnterior);

        if (!contaAnterior.getId().equals(novaConta.getId())) {
            contaRepository.save(novaConta);
        }

        return TransacaoMapper.paraResposta(transacaoAtualizada);
    }

    @Override
    @Transactional
    public void excluir(Long id) {

        Transacao transacao = buscarTransacaoDoUsuario(id);

        Conta conta = transacao.getConta();

        BigDecimal saldoFinal = calcularSaldoAposReversao(
                conta.getSaldo(),
                transacao.getTipoTransacao(),
                transacao.getValor()
        );

        validarSaldoNaoNegativo(saldoFinal);

        conta.setSaldo(saldoFinal);

        contaRepository.save(conta);

        transacaoRepository.delete(transacao);
    }

    private Transacao buscarTransacaoDoUsuario(Long id) {
        return transacaoRepository.findByIdAndContaUsuarioId(
                        id, usuarioAutenticadoService.obterUsuario().getId())
                .orElseThrow(() -> new TransacaoNaoEncontradaException(id));
    }

    private Conta buscarConta(Long id) {
        return contaRepository.findByIdAndUsuario_Id(id, usuarioAutenticadoService.obterUsuario().getId())
                .orElseThrow(() -> new ContaNaoEncontradaException(id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findByIdAndUsuario_Id(id, usuarioAutenticadoService.obterUsuario().getId())
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));
    }

    private void validarValor(BigDecimal valor) {

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor da transação deve ser maior que zero."
            );
        }
    }

    private void validarContaAtiva(Conta conta) {

        if (!Boolean.TRUE.equals(conta.getAtiva())) {
            throw new IllegalArgumentException(
                    "Não é permitido movimentar uma conta inativa."
            );
        }
    }

    private void validarCategoria(
            TipoTransacao tipoTransacao,
            Categoria categoria) {

        if (tipoTransacao == null) {
            throw new IllegalArgumentException(
                    "O tipo da transação é obrigatório."
            );
        }

        TipoCategoria tipoCategoria =
                tipoTransacao == TipoTransacao.RECEITA
                        ? TipoCategoria.RECEITA
                        : TipoCategoria.DESPESA;

        if (categoria.getTipoCategoria() != tipoCategoria) {
            throw new IllegalArgumentException(
                    "O tipo da categoria não corresponde ao tipo da transação."
            );
        }

        if (!Boolean.TRUE.equals(categoria.getAtiva())) {
            throw new IllegalArgumentException(
                    "Não é permitido utilizar uma categoria inativa."
            );
        }
    }

    private BigDecimal calcularSaldoAposMovimentacao(
            BigDecimal saldoAtual,
            TipoTransacao tipo,
            BigDecimal valor) {

        if (tipo == TipoTransacao.RECEITA) {
            return saldoAtual.add(valor);
        }

        return saldoAtual.subtract(valor);
    }

    private BigDecimal calcularSaldoAposReversao(
            BigDecimal saldoAtual,
            TipoTransacao tipo,
            BigDecimal valor) {

        if (tipo == TipoTransacao.RECEITA) {
            return saldoAtual.subtract(valor);
        }

        return saldoAtual.add(valor);
    }

    private void validarSaldoNaoNegativo(BigDecimal saldo) {

        if (saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "A operação não pode ser realizada porque deixaria o saldo da conta negativo."
            );
        }
    }

    private void atualizarSaldo(
            Conta conta,
            TipoTransacao tipo,
            BigDecimal valor) {

        BigDecimal saldoFinal = calcularSaldoAposMovimentacao(
                conta.getSaldo(),
                tipo,
                valor
        );

        validarSaldoNaoNegativo(saldoFinal);

        conta.setSaldo(saldoFinal);
    }
}
