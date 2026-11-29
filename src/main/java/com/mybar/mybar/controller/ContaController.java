package com.mybar.mybar.controller;

import com.mybar.mybar.model.Sexo;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.mybar.mybar.model.Conta;
import com.mybar.mybar.model.FormaPagamento;
import com.mybar.mybar.service.ContaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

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

    // ---------- Registro de Contas ----------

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

    // ---------- Nova Conta ----------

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

    // ---------- Itens da conta ----------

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

    // ---------- Pagamentos e fechamento ----------

    @GetMapping("/contas/{id}/pagamentos")
    public String pagamentos(@PathVariable Long id, Model model) {
        carregarTelaPagamentos(id, model);
        return "conta-pagamentos";
    }

    @PostMapping("/contas/{id}/pagamentos")
    public String pagar(@PathVariable Long id,
                        @RequestParam FormaPagamento forma,
                        @RequestParam BigDecimal valor,
                        @RequestParam Long garcomId,
                        @RequestParam String senhaGarcom,
                        Model model) {
        try {
            contaService.registrarPagamento(id, forma, valor, garcomId, senhaGarcom);
            return "redirect:/contas/" + id + "/pagamentos";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarTelaPagamentos(id, model);
            model.addAttribute("erro", e.getMessage());
            return "conta-pagamentos";
        }
    }

    @PostMapping("/contas/{id}/pagamentos/{pagamentoId}/excluir")
    public String excluirPagamento(@PathVariable Long id,
                                   @PathVariable Long pagamentoId,
                                   @RequestParam Long adminId,
                                   @RequestParam String senhaAdmin,
                                   Model model) {
        try {
            contaService.removerPagamento(id, pagamentoId, adminId, senhaAdmin);
            return "redirect:/contas/" + id + "/pagamentos";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarTelaPagamentos(id, model);
            model.addAttribute("erro", e.getMessage());
            return "conta-pagamentos";
        }
    }

    @PostMapping("/contas/{id}/fechar")
    public String fechar(@PathVariable Long id, Model model) {
        try {
            contaService.concluirFechamento(id);
            return "redirect:/contas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            carregarTelaPagamentos(id, model);
            model.addAttribute("erro", e.getMessage());
            return "conta-pagamentos";
        }
    }

    // Recalcula ingresso e gorjeta; se faltar a configuração do ingresso, mostra o erro na tela
    private void carregarTelaPagamentos(Long id, Model model) {
        Conta conta;
        try {
            conta = contaService.prepararFechamento(id);
        } catch (IllegalStateException e) {
            conta = contaService.buscarPorId(id);
            model.addAttribute("erro", e.getMessage());
        }
        model.addAttribute("conta", conta);
        model.addAttribute("formas", FormaPagamento.values());
    }

        // ---------- Visualizar, alterar e excluir conta ----------

    @GetMapping("/contas/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("conta", contaService.buscarPorId(id));
        model.addAttribute("somenteLeitura", true);
        return "conta-edicao";
    }

    @GetMapping("/contas/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Conta conta = contaService.buscarPorId(id);
        model.addAttribute("conta", conta);
        model.addAttribute("somenteLeitura", !conta.isAberta());
        return "conta-edicao";
    }

    @PostMapping("/contas/{id}/editar")
    public String atualizar(@PathVariable Long id,
                            @RequestParam Integer numero,
                            @RequestParam String nome,
                            @RequestParam(required = false) String celular,
                            @RequestParam Sexo sexo,
                            RedirectAttributes redirect) {
        try {
            contaService.atualizarConta(id, numero, nome, celular, sexo);
            return "redirect:/contas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/contas/" + id + "/editar";
        }
    }

    @PostMapping("/contas/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            contaService.excluirConta(id);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/contas";
    }
}