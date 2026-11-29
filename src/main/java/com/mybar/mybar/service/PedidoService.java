package com.mybar.mybar.service;

import com.mybar.mybar.model.ItemConta;
import com.mybar.mybar.model.StatusItem;
import com.mybar.mybar.model.TipoUsuario;
import com.mybar.mybar.model.Usuario;
import com.mybar.mybar.repository.ItemContaRepository;
import com.mybar.mybar.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PedidoService {

    private final ItemContaRepository itemContaRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(ItemContaRepository itemContaRepository,
                         UsuarioRepository usuarioRepository) {
        this.itemContaRepository = itemContaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Pesquisa ordenada: Solicitado, depois Recebido, depois Entregue
    public List<ItemConta> pesquisar(Integer numero, StatusItem status,
                                     String cliente, boolean somenteCozinha) {
        List<ItemConta> itens = new ArrayList<>(itemContaRepository.pesquisar(
                numero,
                status,
                somenteCozinha ? Boolean.TRUE : null,
                cliente == null ? "" : cliente.trim()));

        itens.sort(Comparator
                .comparing(ItemConta::getStatus)
                .thenComparing(ItemConta::getDataHoraPedido,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        return itens;
    }

    private ItemConta buscar(Long id) {
        return itemContaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
    }

    private boolean ehDaCozinha(ItemConta item) {
        return item.getItem().getTipo() != null && item.getItem().getTipo().isCozinha();
    }

    // Receber: pela Cozinha (UC7) ou pelo Balcão (UC8)
    @Transactional
    public void receber(Long itemContaId, boolean pelaCozinha) {
        ItemConta item = buscar(itemContaId);
        boolean daCozinha = ehDaCozinha(item);

        if (pelaCozinha && !daCozinha) {
            throw new IllegalStateException("Este item não é da cozinha.");
        }
        if (!pelaCozinha && daCozinha) {
            throw new IllegalStateException("Itens da cozinha são recebidos pela cozinha.");
        }
        if (item.getStatus() != StatusItem.SOLICITADO) {
            throw new IllegalStateException("Só é possível receber itens com status Solicitado.");
        }

        item.setStatus(StatusItem.RECEBIDO);
        item.setDataHoraRecebimento(LocalDateTime.now());
        itemContaRepository.save(item);
    }

    // UC7: a Cozinha entrega o item pronto
    @Transactional
    public void entregarCozinha(Long itemContaId) {
        ItemConta item = buscar(itemContaId);

        if (!ehDaCozinha(item)) {
            throw new IllegalStateException("Este item não é da cozinha.");
        }
        if (item.getStatus() != StatusItem.RECEBIDO) {
            throw new IllegalStateException("Só é possível entregar itens com status Recebido.");
        }

        item.setStatus(StatusItem.ENTREGUE);
        item.setDataHoraEntrega(LocalDateTime.now());
        itemContaRepository.save(item);
    }

    // UC8: o atendente entrega o item ao garçom
    @Transactional
    public void entregarBalcao(Long itemContaId, Long garcomId,
                               Long atendenteId, String senhaAtendente) {
        ItemConta item = buscar(itemContaId);

        Usuario garcom = usuarioRepository.findById(garcomId)
                .orElseThrow(() -> new IllegalArgumentException("Garçom não encontrado."));
        if (garcom.getTipo() != TipoUsuario.GARCOM) {
            throw new IllegalArgumentException("O código informado não é de um garçom.");
        }

        Usuario atendente = usuarioRepository.findById(atendenteId)
                .orElseThrow(() -> new IllegalArgumentException("Atendente não encontrado."));
        if (atendente.getTipo() != TipoUsuario.ATENDENTE_BALCAO
                || !atendente.getSenha().equals(senhaAtendente)) {
            throw new IllegalArgumentException("Código ou senha do atendente inválidos.");
        }

        if (item.getStatus() != StatusItem.RECEBIDO) {
            throw new IllegalStateException("Só é possível entregar itens com status Recebido.");
        }

        item.setStatus(StatusItem.ENTREGUE);
        item.setDataHoraEntrega(LocalDateTime.now());
        item.setGarcomEntrega(garcom);
        itemContaRepository.save(item);
    }
}