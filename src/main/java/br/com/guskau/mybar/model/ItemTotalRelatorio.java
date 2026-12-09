package br.com.guskau.mybar.model;

import java.math.BigDecimal;

public class ItemTotalRelatorio {

    private String descricao;
    private BigDecimal valor;

    public ItemTotalRelatorio() {
    }

    public ItemTotalRelatorio(String descricao, BigDecimal valor) {
        this.descricao = descricao;
        this.valor = valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}