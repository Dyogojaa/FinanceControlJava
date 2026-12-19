package br.com.financecontrol.conta.service;

import br.com.financecontrol.conta.dto.ContaCadastroDTO;
import br.com.financecontrol.conta.dto.ContaRespostaDTO;

import java.util.List;

public interface IContaService {

    List<ContaRespostaDTO> listarTodas();

    ContaRespostaDTO buscarPorId(Long id);

    ContaRespostaDTO salvar(ContaCadastroDTO dto);

    ContaRespostaDTO atualizar(Long id, ContaCadastroDTO dto);

    void excluir(Long id);
}