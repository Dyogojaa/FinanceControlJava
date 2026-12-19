package br.com.financecontrol.conta.dto;

import br.com.financecontrol.comum.enums.Moeda;
import br.com.financecontrol.conta.entity.TipoConta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ContaCadastroDTO {

    @NotBlank(message = "O nome da conta é obrigatório.")
    @Size(max = 100, message = "O nome da conta deve ter no máximo 100 caracteres.")
    private String nome;

    @Size(max = 100, message = "O nome do banco deve ter no máximo 100 caracteres.")
    private String nomeBanco;

    @NotNull(message = "O tipo da conta é obrigatório.")
    private TipoConta tipoConta;

    private Moeda moeda = Moeda.BRL;

    @NotNull(message = "O saldo é obrigatório.")
    @PositiveOrZero(message = "O saldo não pode ser negativo.")
    private BigDecimal saldo;

    @NotNull(message = "O status da conta é obrigatório.")
    private Boolean ativa;

    public ContaCadastroDTO() {
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getNomeBanco() { return nomeBanco; }
    public void setNomeBanco(String nomeBanco) { this.nomeBanco = nomeBanco; }

    public TipoConta getTipoConta() { return tipoConta; }
    public void setTipoConta(TipoConta tipoConta) { this.tipoConta = tipoConta; }

    public Moeda getMoeda() { return moeda; }
    public void setMoeda(Moeda moeda) { this.moeda = moeda; }

    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }

    public Boolean getAtiva() { return ativa; }
    public void setAtiva(Boolean ativa) { this.ativa = ativa; }
}
