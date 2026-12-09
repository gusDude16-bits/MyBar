package br.com.guskau.mybar.model.enums;

public enum FormaPagamento {
    ESPECIE("Dinheiro (Espécie)"),
    DEBITO("Débito"),
    CREDITO("Crédito"),
    PIX("Pix");

    private final String descricao;

    FormaPagamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}