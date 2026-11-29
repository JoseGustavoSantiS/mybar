package com.mybar.mybar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 14)
    private String cpf;

    @Column(nullable = false)
    private String nome;

    private String celular;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sexo sexo;

    @Column(nullable = false)
    private LocalDateTime dataHoraAbertura;

    private boolean aberta = true;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorIngresso;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorGorjeta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "garcom_id")
    private Usuario garcom;

    @OneToMany(mappedBy = "conta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemConta> itens = new ArrayList<>();

    @OneToMany(mappedBy = "conta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pagamento> pagamentos = new ArrayList<>();

    // Preenche os dois lados da relacao
    public void adicionarItem(ItemConta item) {
        itens.add(item);
        item.setConta(this);
    }

    public void adicionarPagamento(Pagamento pagamento) {
        pagamentos.add(pagamento);
        pagamento.setConta(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }

    public Sexo getSexo() { return sexo; }
    public void setSexo(Sexo sexo) { this.sexo = sexo; }

    public LocalDateTime getDataHoraAbertura() { return dataHoraAbertura; }
    public void setDataHoraAbertura(LocalDateTime dataHoraAbertura) { this.dataHoraAbertura = dataHoraAbertura; }

    public boolean isAberta() { return aberta; }
    public void setAberta(boolean aberta) { this.aberta = aberta; }

    public Usuario getGarcom() { return garcom; }
    public void setGarcom(Usuario garcom) { this.garcom = garcom; }

    public List<ItemConta> getItens() { return itens; }
    public void setItens(List<ItemConta> itens) { this.itens = itens; }

    public List<Pagamento> getPagamentos() { return pagamentos; }
    public void setPagamentos(List<Pagamento> pagamentos) { this.pagamentos = pagamentos; }

        public BigDecimal getTotalItens() {
        return itens.stream()
                .map(ItemConta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getValorIngresso() {
        return valorIngresso == null ? BigDecimal.ZERO : valorIngresso;
    }
    public void setValorIngresso(BigDecimal valorIngresso) { this.valorIngresso = valorIngresso; }

    public BigDecimal getValorGorjeta() {
        return valorGorjeta == null ? BigDecimal.ZERO : valorGorjeta;
    }
    public void setValorGorjeta(BigDecimal valorGorjeta) { this.valorGorjeta = valorGorjeta; }

    public BigDecimal getValorTotal() {
        return getTotalItens().add(getValorIngresso()).add(getValorGorjeta());
    }

    public BigDecimal getTotalPago() {
        return pagamentos.stream()
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getSaldo() {
        return getValorTotal().subtract(getTotalPago());
    }

    public String getDataHoraAberturaFormatada() {
        return dataHoraAbertura == null ? "-"
                : dataHoraAbertura.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

}
