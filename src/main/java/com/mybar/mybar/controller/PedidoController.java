package com.mybar.mybar.controller;

import com.mybar.mybar.model.StatusItem;
import com.mybar.mybar.service.PedidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // ---------- UC7: Controle da Cozinha ----------

    @GetMapping("/cozinha")
    public String cozinha(@RequestParam(required = false) Integer numero,
                          @RequestParam(required = false) StatusItem status,
                          Model model) {
        carregarCozinha(numero, status, model);
        return "cozinha";
    }

    @PostMapping("/cozinha/{id}/receber")
    public String cozinhaReceber(@PathVariable Long id, Model model) {
        try {
            pedidoService.receber(id, true);
            return "redirect:/cozinha";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarCozinha(null, null, model);
            model.addAttribute("erro", e.getMessage());
            return "cozinha";
        }
    }

    @PostMapping("/cozinha/{id}/entregar")
    public String cozinhaEntregar(@PathVariable Long id, Model model) {
        try {
            pedidoService.entregarCozinha(id);
            return "redirect:/cozinha";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarCozinha(null, null, model);
            model.addAttribute("erro", e.getMessage());
            return "cozinha";
        }
    }

    private void carregarCozinha(Integer numero, StatusItem status, Model model) {
        model.addAttribute("itens", pedidoService.pesquisar(numero, status, null, true));
        model.addAttribute("numero", numero);
        model.addAttribute("status", status);
        model.addAttribute("statusLista", StatusItem.values());
    }

    // ---------- UC8: Controle de Entregas ----------

    @GetMapping("/entregas")
    public String entregas(@RequestParam(required = false) Integer numero,
                           @RequestParam(required = false) String cliente,
                           Model model) {
        carregarEntregas(numero, cliente, model);
        return "entregas";
    }

    @PostMapping("/entregas/{id}/receber")
    public String entregasReceber(@PathVariable Long id, Model model) {
        try {
            pedidoService.receber(id, false);
            return "redirect:/entregas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarEntregas(null, null, model);
            model.addAttribute("erro", e.getMessage());
            return "entregas";
        }
    }

    @PostMapping("/entregas/{id}/entregar")
    public String entregasEntregar(@PathVariable Long id,
                                   @RequestParam Long garcomId,
                                   @RequestParam Long atendenteId,
                                   @RequestParam String senhaAtendente,
                                   Model model) {
        try {
            pedidoService.entregarBalcao(id, garcomId, atendenteId, senhaAtendente);
            return "redirect:/entregas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarEntregas(null, null, model);
            model.addAttribute("erro", e.getMessage());
            return "entregas";
        }
    }

    private void carregarEntregas(Integer numero, String cliente, Model model) {
        model.addAttribute("itens", pedidoService.pesquisar(numero, null, cliente, false));
        model.addAttribute("numero", numero);
        model.addAttribute("cliente", cliente);
    }
}