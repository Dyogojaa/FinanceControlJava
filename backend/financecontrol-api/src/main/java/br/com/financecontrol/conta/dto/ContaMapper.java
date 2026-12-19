package br.com.financecontrol.conta.dto;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.entity.Conta;

public class ContaMapper {

    public static Conta paraEntidade(ContaCadastroDTO dto) {

        Conta conta = new Conta();

        conta.setNome(dto.getNome());
        conta.setNomeBanco(dto.getNomeBanco());
        conta.setTipoConta(dto.getTipoConta());
        conta.setMoeda(dto.getMoeda() != null ? dto.getMoeda() : Moeda.BRL);
        conta.setSaldo(dto.getSaldo());
        conta.setAtiva(dto.getAtiva());

        return conta;
    }

    public static ContaRespostaDTO paraResposta(Conta conta) {

        return new ContaRespostaDTO(
                conta.getId(),
                conta.getNome(),
                conta.getNomeBanco(),
                conta.getTipoConta(),
                conta.getMoeda(),
                conta.getSaldo(),
                conta.getAtiva()
        );
    }
}
