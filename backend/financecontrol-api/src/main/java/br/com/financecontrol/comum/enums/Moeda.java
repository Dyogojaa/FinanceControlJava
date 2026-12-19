
package br.com.financecontrol.comum.enums;

public enum Moeda {

    BRL("Real brasileiro", "R$"),
    USD("Dólar americano", "US$"),
    EUR("Euro", "€"),
    GBP("Libra esterlina", "£"),
    CAD("Dólar canadense", "C$"),
    JPY("Iene japonês", "¥");

    private final String descricao;
    private final String simbolo;

    Moeda(String descricao, String simbolo) {
        this.descricao = descricao;
        this.simbolo = simbolo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getSimbolo() {
        return simbolo;
    }
}
