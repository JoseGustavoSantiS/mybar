package com.mybar.mybar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

// PROVISÓRIO: será substituído pela versão do Noé (UC4)
@Entity
public class Configuracao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 10, scale = 2)
    private BigDecimal ingressoMasculino;

    @Column(precision = 10, scale = 2)
    private BigDecimal ingressoFeminino;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getIngressoMasculino() { return ingressoMasculino; }
    public void setIngressoMasculino(BigDecimal ingressoMasculino) { this.ingressoMasculino = ingressoMasculino; }

    public BigDecimal getIngressoFeminino() { return ingressoFeminino; }
    public void setIngressoFeminino(BigDecimal ingressoFeminino) { this.ingressoFeminino = ingressoFeminino; }
}