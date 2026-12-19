
package br.com.financecontrol.transacao.service;

import br.com.financecontrol.transacao.dto.TransacaoCadastroDTO;
import br.com.financecontrol.transacao.dto.TransacaoRespostaDTO;

import java.util.List;

public interface ITransacaoService {

    List<TransacaoRespostaDTO> listarTodas();

    TransacaoRespostaDTO buscarPorId(Long id);

    TransacaoRespostaDTO salvar(TransacaoCadastroDTO dto);

    TransacaoRespostaDTO atualizar(Long id, TransacaoCadastroDTO dto);

    void excluir(Long id);
}
