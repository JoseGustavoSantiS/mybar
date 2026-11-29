package com.mybar.mybar.service;

import java.util.List;
import com.mybar.mybar.model.*;
import com.mybar.mybar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ItemCardapioRepository itemCardapioRepository;

    public ContaService(ContaRepository contaRepository,
                        UsuarioRepository usuarioRepository,
                        ItemCardapioRepository itemCardapioRepository) {
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
        this.itemCardapioRepository = itemCardapioRepository;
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

    // ---------- UC1: Gestão de Contas ----------

    // Nova Conta
    @Transactional
    public Conta abrirConta(Conta conta, Long garcomId, String senhaGarcom) {
        Usuario garcom = verificarGarcom(garcomId, senhaGarcom);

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
        // Tela de pesquisa de contas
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
}