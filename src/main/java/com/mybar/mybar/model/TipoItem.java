package com.mybar.mybar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class TipoItem {

    // código de 4 dígitos informado manualmente, sem @GeneratedValue
    @Id
    private Long id;

    @Column(nullable = false, length = 255)
    private String descricao;

    // percentual: 10 significa 10%
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gorjeta;

    @Column(nullable = false)
    private boolean cozinha;

    @Column(nullable = false)
    private boolean ativo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getGorjeta() { return gorjeta; }
    public void setGorjeta(BigDecimal gorjeta) { this.gorjeta = gorjeta; }

    public boolean isCozinha() { return cozinha; }
    public void setCozinha(boolean cozinha) { this.cozinha = cozinha; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
