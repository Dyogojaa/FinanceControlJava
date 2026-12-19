
package br.com.financecontrol.transferencia.service;

import br.com.financecontrol.transferencia.dto.TransferenciaCadastroDTO;
import br.com.financecontrol.transferencia.dto.TransferenciaRespostaDTO;

import java.util.List;

public interface ITransferenciaService {

    TransferenciaRespostaDTO cadastrar(
            TransferenciaCadastroDTO dto);

    List<TransferenciaRespostaDTO> listar();
}
