package com.mybar.mybar.service;

import com.mybar.mybar.util.CpfUtil;
import com.mybar.mybar.model.*;
import com.mybar.mybar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ItemCardapioRepository itemCardapioRepository;
    private final ConfiguracaoRepository configuracaoRepository;

    public ContaService(ContaRepository contaRepository,
                        UsuarioRepository usuarioRepository,
                        ItemCardapioRepository itemCardapioRepository,
                        ConfiguracaoRepository configuracaoRepository) {
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
        this.itemCardapioRepository = itemCardapioRepository;
        this.configuracaoRepository = configuracaoRepository;
    }

    // ---------- Métodos auxiliares ----------

    // Subfluxo "Verificar Senha de Garçom"
    private Usuario verificarGarcom(Long garcomId, String senha) {
        Usuario garcom = usuarioRepository.findById(garcomId)
                .orElseThrow(() -> new IllegalArgumentException("Garçom não encontrado."));
        if (garcom.getTipo() != TipoUsuario.GARCOM || !garcom.getSenha().equals(senha)) {
            throw new IllegalArgumentException("Código ou senha do garçom inválidos.");
        }
        return garcom;
    }

    // Confirmação de exclusão: usuário e senha de um administrador
    private Usuario verificarAdministrador(Long adminId, String senha) {
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Administrador não encontrado."));
        if (admin.getTipo() != TipoUsuario.ADMINISTRADOR || !admin.getSenha().equals(senha)) {
            throw new IllegalArgumentException("Usuário ou senha de administrador inválidos.");
        }
        return admin;
    }

    private Conta buscarContaAberta(Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
        if (!conta.isAberta()) {
            throw new IllegalStateException("A conta está fechada.");
        }
        return conta;
    }

    // ---------- Consultas ----------

    public List<Conta> pesquisar(Integer numero, String cpf, String nome, Boolean aberta) {
        return contaRepository.pesquisar(
                numero,
                cpf == null ? "" : cpf.trim(),
                nome == null ? "" : nome.trim(),
                aberta);
    }

    public Conta buscarPorId(Long id) {
        return contaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
    }

    public List<ItemCardapio> listarCardapio() {
        return itemCardapioRepository.findAll();
    }

    // ---------- UC1: Gestão de Contas ----------

    // Nova Conta
        // Nova Conta
    @Transactional
    public Conta abrirConta(Conta conta, Long garcomId, String senhaGarcom) {
        Usuario garcom = verificarGarcom(garcomId, senhaGarcom);

        if (!CpfUtil.valido(conta.getCpf())) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        conta.setCpf(CpfUtil.formatar(conta.getCpf()));

        if (contaRepository.existsByCpfAndAbertaTrue(conta.getCpf())) {
            throw new IllegalStateException("Já existe uma conta aberta para este CPF.");
        }
        if (contaRepository.existsByNumeroAndAbertaTrue(conta.getNumero())) {
            throw new IllegalStateException("Este número de conta já está em uso.");
        }

        conta.setGarcom(garcom);
        conta.setDataHoraAbertura(LocalDateTime.now());
        conta.setAberta(true);
        return contaRepository.save(conta);
    }

    // Lançar Item em Conta
    @Transactional
    public Conta lancarItem(Long contaId, Long itemId, int quantidade,
                            Long garcomId, String senhaGarcom) {
        verificarGarcom(garcomId, senhaGarcom);
        Conta conta = buscarContaAberta(contaId);

        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        ItemCardapio item = itemCardapioRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item do cardápio não encontrado."));

        ItemConta itemConta = new ItemConta();
        itemConta.setItem(item);
        itemConta.setQuantidade(quantidade);
        itemConta.setValorUnitario(item.getValorUnitario()); // preço congelado no lançamento
        itemConta.setDataHoraPedido(LocalDateTime.now());    // status já nasce SOLICITADO

        conta.adicionarItem(itemConta);
        return contaRepository.save(conta);
    }

    // Excluir item lançado (só com autorização de administrador)
    @Transactional
    public Conta removerItem(Long contaId, Long itemContaId,
                             Long adminId, String senhaAdmin) {
        verificarAdministrador(adminId, senhaAdmin);
        Conta conta = buscarContaAberta(contaId);

        boolean removido = conta.getItens()
                .removeIf(i -> i.getId().equals(itemContaId));
        if (!removido) {
            throw new IllegalArgumentException("Item não encontrado nesta conta.");
        }
        return contaRepository.save(conta); // orphanRemoval apaga o item do banco
    }

    // Registrar pagamento (pode haver vários, de formas diferentes)
    @Transactional
    public Conta registrarPagamento(Long contaId, FormaPagamento forma, BigDecimal valor,
                                    Long garcomId, String senhaGarcom) {
        verificarGarcom(garcomId, senhaGarcom);
        Conta conta = buscarContaAberta(contaId);

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero.");
        }

        Pagamento pagamento = new Pagamento();
        pagamento.setForma(forma);
        pagamento.setValor(valor);

        conta.adicionarPagamento(pagamento);
        return contaRepository.save(conta);
    }

    // Excluir pagamento (só com autorização de administrador)
    @Transactional
    public Conta removerPagamento(Long contaId, Long pagamentoId,
                                  Long adminId, String senhaAdmin) {
        verificarAdministrador(adminId, senhaAdmin);
        Conta conta = buscarContaAberta(contaId);

        boolean removido = conta.getPagamentos()
                .removeIf(p -> p.getId().equals(pagamentoId));
        if (!removido) {
            throw new IllegalArgumentException("Pagamento não encontrado nesta conta.");
        }
        return contaRepository.save(conta);
    }

    // ---------- Fechamento de Conta ----------

    // Ingresso (valor da configuração para o sexo do cliente) e
    // gorjeta (percentual do tipo de cada item, somada num valor só)
    private void recalcularFechamento(Conta conta) {
        Configuracao config = configuracaoRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Configure o valor do ingresso antes de fechar contas."));

        BigDecimal ingresso = conta.getSexo() == Sexo.MASCULINO
                ? config.getIngressoMasculino()
                : config.getIngressoFeminino();

        BigDecimal gorjeta = BigDecimal.ZERO;
        for (ItemConta ic : conta.getItens()) {
            TipoItem tipo = ic.getItem().getTipo();
            if (tipo != null && tipo.getGorjeta() != null) {
                BigDecimal parcela = ic.getSubtotal()
                        .multiply(tipo.getGorjeta())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                gorjeta = gorjeta.add(parcela);
            }
        }

        conta.setValorIngresso(ingresso);
        conta.setValorGorjeta(gorjeta);
    }

    // Abre a Tela de Fechamento: recalcula ingresso e gorjeta da conta aberta
    @Transactional
    public Conta prepararFechamento(Long contaId) {
        Conta conta = buscarPorId(contaId);
        if (conta.isAberta()) {
            recalcularFechamento(conta);
            contaRepository.save(conta);
        }
        return conta;
    }

    // Concluir Fechamento: os pagamentos precisam bater com o valor total
    @Transactional
    public Conta concluirFechamento(Long contaId) {
        Conta conta = buscarContaAberta(contaId);
        recalcularFechamento(conta);

        if (conta.getTotalPago().compareTo(conta.getValorTotal()) != 0) {
            throw new IllegalStateException("A soma dos pagamentos (R$ " + conta.getTotalPago()
                    + ") não confere com o valor total da conta (R$ " + conta.getValorTotal() + ").");
        }

        conta.setAberta(false);
        return contaRepository.save(conta);
    }

        // Alteração de conta (CPF não muda)
    @Transactional
    public Conta atualizarConta(Long id, Integer novoNumero, String nome,
                                String celular, Sexo sexo) {
        Conta conta = buscarContaAberta(id);

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do cliente.");
        }
        if (sexo == null) {
            throw new IllegalArgumentException("Informe o sexo do cliente.");
        }
        if (novoNumero == null || novoNumero < 1 || novoNumero > 9999) {
            throw new IllegalArgumentException("O número da conta deve ter até 4 dígitos.");
        }

        if (!novoNumero.equals(conta.getNumero())) {
            if (!conta.getItens().isEmpty()) {
                throw new IllegalStateException(
                        "O número da conta não pode ser alterado porque já há itens lançados.");
            }
            if (contaRepository.existsByNumeroAndAbertaTrue(novoNumero)) {
                throw new IllegalStateException("Este número de conta já está em uso.");
            }
            conta.setNumero(novoNumero);
        }

        conta.setNome(nome.trim());
        conta.setCelular(celular == null ? null : celular.trim());
        conta.setSexo(sexo);
        return contaRepository.save(conta);
    }

    // Exclusão de conta: só aberta e sem nenhum pedido registrado
    @Transactional
    public void excluirConta(Long id) {
        Conta conta = buscarPorId(id);

        if (!conta.isAberta()) {
            throw new IllegalStateException("Só é possível excluir contas abertas.");
        }
        if (!conta.getItens().isEmpty()) {
            throw new IllegalStateException(
                    "Não é possível excluir: a conta já tem pedidos registrados.");
        }
        contaRepository.delete(conta);
    }
}