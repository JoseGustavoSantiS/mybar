package com.mybar.mybar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class ItemConta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conta_id")
    private Conta conta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id")
    private ItemCardapio item;

    @Column(nullable = false)
    private int quantidade;

    // preco copiado do cardapio na hora do lancamento
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusItem status = StatusItem.SOLICITADO;

    private LocalDateTime dataHoraPedido;
    private LocalDateTime dataHoraRecebimento;
    private LocalDateTime dataHoraEntrega;

    // so preenchido na entrega (UC8)
    @ManyToOne
    @JoinColumn(name = "garcom_entrega_id")
    private Usuario garcomEntrega;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Conta getConta() { return conta; }
    public void setConta(Conta conta) { this.conta = conta; }

    public ItemCardapio getItem() { return item; }
    public void setItem(ItemCardapio item) { this.item = item; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }

    public StatusItem getStatus() { return status; }
    public void setStatus(StatusItem status) { this.status = status; }

    public LocalDateTime getDataHoraPedido() { return dataHoraPedido; }
    public void setDataHoraPedido(LocalDateTime dataHoraPedido) { this.dataHoraPedido = dataHoraPedido; }

    public LocalDateTime getDataHoraRecebimento() { return dataHoraRecebimento; }
    public void setDataHoraRecebimento(LocalDateTime dataHoraRecebimento) { this.dataHoraRecebimento = dataHoraRecebimento; }

    public LocalDateTime getDataHoraEntrega() { return dataHoraEntrega; }
    public void setDataHoraEntrega(LocalDateTime dataHoraEntrega) { this.dataHoraEntrega = dataHoraEntrega; }

    public Usuario getGarcomEntrega() { return garcomEntrega; }
    public void setGarcomEntrega(Usuario garcomEntrega) { this.garcomEntrega = garcomEntrega; }

        public BigDecimal getSubtotal() {
        return valorUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public String getDataHoraPedidoFormatada() {
        return dataHoraPedido == null ? "-"
                : dataHoraPedido.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

}
