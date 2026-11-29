package com.mybar.mybar.controller;

import org.springframework.web.bind.annotation.PathVariable;
import com.mybar.mybar.model.Conta;
import com.mybar.mybar.service.ContaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/contas";
    }

    // Tela de Registro de Contas
    @GetMapping("/contas")
    public String listar(@RequestParam(required = false) Integer numero,
                         @RequestParam(required = false) String cpf,
                         @RequestParam(required = false) String nome,
                         @RequestParam(required = false) Boolean aberta,
                         Model model) {
        model.addAttribute("contas", contaService.pesquisar(numero, cpf, nome, aberta));
        model.addAttribute("numero", numero);
        model.addAttribute("cpf", cpf);
        model.addAttribute("nome", nome);
        model.addAttribute("aberta", aberta);
        return "contas";
    }

    // Tela de Edição de Conta (nova conta)
    @GetMapping("/contas/nova")
    public String nova(Model model) {
        model.addAttribute("conta", new Conta());
        return "conta-form";
    }

    @PostMapping("/contas")
    public String salvar(@ModelAttribute("conta") Conta conta,
                         @RequestParam Long garcomId,
                         @RequestParam String senhaGarcom,
                         Model model) {
        try {
            contaService.abrirConta(conta, garcomId, senhaGarcom);
            return "redirect:/contas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("garcomId", garcomId);
            return "conta-form";
        }
    }
        // Tela de Registro de Itens em Conta
    @GetMapping("/contas/{id}/itens")
    public String itens(@PathVariable Long id, Model model) {
        carregarTelaItens(id, model);
        return "conta-itens";
    }

    @PostMapping("/contas/{id}/itens")
    public String lancar(@PathVariable Long id,
                         @RequestParam Long itemId,
                         @RequestParam int quantidade,
                         @RequestParam Long garcomId,
                         @RequestParam String senhaGarcom,
                         Model model) {
        try {
            contaService.lancarItem(id, itemId, quantidade, garcomId, senhaGarcom);
            return "redirect:/contas/" + id + "/itens";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarTelaItens(id, model);
            model.addAttribute("erro", e.getMessage());
            return "conta-itens";
        }
    }

    @PostMapping("/contas/{id}/itens/{itemContaId}/excluir")
    public String excluirItem(@PathVariable Long id,
                              @PathVariable Long itemContaId,
                              @RequestParam Long adminId,
                              @RequestParam String senhaAdmin,
                              Model model) {
        try {
            contaService.removerItem(id, itemContaId, adminId, senhaAdmin);
            return "redirect:/contas/" + id + "/itens";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarTelaItens(id, model);
            model.addAttribute("erro", e.getMessage());
            return "conta-itens";
        }
    }

    private void carregarTelaItens(Long id, Model model) {
        model.addAttribute("conta", contaService.buscarPorId(id));
        model.addAttribute("cardapio", contaService.listarCardapio());
    }
}