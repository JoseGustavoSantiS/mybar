package com.mybar.mybar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

// PROVISÓRIO: será substituído pela versão do Noé (UC3)
@Entity
public class TipoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;

    // percentual: 10 significa 10%
    @Column(precision = 5, scale = 2)
    private BigDecimal gorjeta;

    private boolean cozinha;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getGorjeta() { return gorjeta; }
    public void setGorjeta(BigDecimal gorjeta) { this.gorjeta = gorjeta; }

    public boolean isCozinha() { return cozinha; }
    public void setCozinha(boolean cozinha) { this.cozinha = cozinha; }
}