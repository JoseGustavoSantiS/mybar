package com.mybar.mybar.model;

public enum FormaPagamento {
    CREDITO("Crédito"),
    DEBITO("Débito"),
    PIX("Pix"),
    ESPECIE("Espécie (dinheiro)"),
    ENTREGA_DE_ITENS("Entrega de itens");

    private final String descricao;

    FormaPagamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}