package com.mybar.mybar.service;

import com.mybar.mybar.model.Conta;
import com.mybar.mybar.model.FormaPagamento;
import com.mybar.mybar.model.ItemConta;
import com.mybar.mybar.model.Pagamento;
import com.mybar.mybar.model.TipoItem;
import com.mybar.mybar.repository.ContaRepository;
import com.mybar.mybar.repository.TipoItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class RelatorioService {

    private final ContaRepository contaRepository;
    private final TipoItemRepository tipoItemRepository;

    public RelatorioService(ContaRepository contaRepository,
                            TipoItemRepository tipoItemRepository) {
        this.contaRepository = contaRepository;
        this.tipoItemRepository = tipoItemRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioContas gerar(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Informe a data inicial e a data final.");
        }
        if (fim.isBefore(inicio)) {
            throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
        }

        List<Conta> contas = contaRepository.fechadasNoPeriodo(
                inicio.atStartOfDay(),
                fim.plusDays(1).atStartOfDay());

        BigDecimal faturamento = BigDecimal.ZERO;
        BigDecimal entradas = BigDecimal.ZERO;
        BigDecimal gorjetas = BigDecimal.ZERO;

        // todos os tipos cadastrados aparecem, mesmo sem venda no período
        Map<String, BigDecimal> porTipo = new TreeMap<>();
        for (TipoItem tipo : tipoItemRepository.findAll()) {
            if (tipo.getDescricao() != null) {
                porTipo.put(tipo.getDescricao(), BigDecimal.ZERO);
            }
        }

        Map<FormaPagamento, BigDecimal> porForma = new EnumMap<>(FormaPagamento.class);
        for (FormaPagamento forma : FormaPagamento.values()) {
            porForma.put(forma, BigDecimal.ZERO);
        }

        for (Conta conta : contas) {
            faturamento = faturamento.add(conta.getValorTotal());
            entradas = entradas.add(conta.getValorIngresso());
            gorjetas = gorjetas.add(conta.getValorGorjeta());

            for (ItemConta ic : conta.getItens()) {
                String tipo = ic.getItem().getTipo() != null
                        ? ic.getItem().getTipo().getDescricao()
                        : "Sem tipo";
                porTipo.merge(tipo, ic.getSubtotal(), BigDecimal::add);
            }

            for (Pagamento p : conta.getPagamentos()) {
                porForma.merge(p.getForma(), p.getValor(), BigDecimal::add);
            }
        }

        BigDecimal ticketMedio = contas.isEmpty()
                ? BigDecimal.ZERO
                : faturamento.divide(BigDecimal.valueOf(contas.size()), 2, RoundingMode.HALF_UP);

        return new RelatorioContas(inicio, fim, contas.size(), ticketMedio,
                faturamento, entradas, porTipo, gorjetas, porForma);
    }
}