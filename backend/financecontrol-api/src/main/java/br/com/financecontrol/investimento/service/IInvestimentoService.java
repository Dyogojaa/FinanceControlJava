
package br.com.financecontrol.investimento.service;

import br.com.financecontrol.investimento.dto.InvestimentoCadastroDTO;
import br.com.financecontrol.investimento.dto.InvestimentoRespostaDTO;
import br.com.financecontrol.investimento.dto.ResgateCadastroDTO;
import br.com.financecontrol.investimento.dto.ResgateRespostaDTO;

import java.util.List;

public interface IInvestimentoService {

    InvestimentoRespostaDTO cadastrar(
            InvestimentoCadastroDTO dto);

    List<InvestimentoRespostaDTO> listar();

    ResgateRespostaDTO resgatar(
            ResgateCadastroDTO dto);

    List<ResgateRespostaDTO> listarResgates(Long investimentoId);
}
