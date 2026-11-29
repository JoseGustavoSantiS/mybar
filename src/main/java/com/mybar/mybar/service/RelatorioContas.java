package com.mybar.mybar.service;

import com.mybar.mybar.model.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public record RelatorioContas(LocalDate inicio,
                              LocalDate fim,
                              int totalContas,
                              BigDecimal ticketMedio,
                              BigDecimal faturamento,
                              BigDecimal entradas,
                              Map<String, BigDecimal> porTipo,
                              BigDecimal gorjetas,
                              Map<FormaPagamento, BigDecimal> porForma) {

    public String periodo() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return inicio.format(f) + " a " + fim.format(f);
    }
}