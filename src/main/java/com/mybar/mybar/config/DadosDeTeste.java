package com.mybar.mybar.config;

import com.mybar.mybar.model.Configuracao;
import com.mybar.mybar.model.ItemCardapio;
import com.mybar.mybar.model.TipoItem;
import com.mybar.mybar.model.TipoUsuario;
import com.mybar.mybar.model.Usuario;
import com.mybar.mybar.repository.ConfiguracaoRepository;
import com.mybar.mybar.repository.ItemCardapioRepository;
import com.mybar.mybar.repository.TipoItemRepository;
import com.mybar.mybar.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// PROVISÓRIO: dados de teste enquanto o cadastro do Noé não existe
@Component
public class DadosDeTeste implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ItemCardapioRepository itemCardapioRepository;
    private final TipoItemRepository tipoItemRepository;
    private final ConfiguracaoRepository configuracaoRepository;

    public DadosDeTeste(UsuarioRepository usuarioRepository,
                        ItemCardapioRepository itemCardapioRepository,
                        TipoItemRepository tipoItemRepository,
                        ConfiguracaoRepository configuracaoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.itemCardapioRepository = itemCardapioRepository;
        this.tipoItemRepository = tipoItemRepository;
        this.configuracaoRepository = configuracaoRepository;
    }

    @Override
    public void run(String... args) {
        criarUsuarios();
        criarTiposEItens();
        criarConfiguracao();
        criarAtendente();
    }

    private void criarUsuarios() {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Usuario garcom = new Usuario();
        garcom.setNome("João Limão");
        garcom.setTipo(TipoUsuario.GARCOM);
        garcom.setSenha("1234");
        garcom = usuarioRepository.save(garcom);

        Usuario admin = new Usuario();
        admin.setNome("Administrador");
        admin.setTipo(TipoUsuario.ADMINISTRADOR);
        admin.setSenha("admin");
        admin = usuarioRepository.save(admin);

        System.out.println(">>> Garçom de teste: código " + garcom.getId() + ", senha 1234");
        System.out.println(">>> Administrador de teste: código " + admin.getId() + ", senha admin");
    }

    private void criarTiposEItens() {
        if (tipoItemRepository.count() > 0) {
            return;
        }

        TipoItem bebida = salvarTipo("Bebida", "10", false);
        TipoItem comida = salvarTipo("Comida", "15", true);

        if (itemCardapioRepository.count() == 0) {
            salvarItem("Coca-cola 290ml", "8.00", bebida);
            salvarItem("Filé com fritas", "60.00", comida);
            salvarItem("Red Bull", "16.00", bebida);
        } else {
            // itens criados antes de existir o tipo
            for (ItemCardapio item : itemCardapioRepository.findAll()) {
                if (item.getTipo() == null) {
                    boolean ehComida = item.getDescricao().toLowerCase().contains("filé");
                    item.setTipo(ehComida ? comida : bebida);
                    itemCardapioRepository.save(item);
                }
            }
        }
    }

    private void criarConfiguracao() {
        if (configuracaoRepository.count() > 0) {
            return;
        }
        Configuracao config = new Configuracao();
        config.setIngressoMasculino(new BigDecimal("50.00"));
        config.setIngressoFeminino(new BigDecimal("10.00"));
        configuracaoRepository.save(config);
    }

    private TipoItem salvarTipo(String descricao, String gorjeta, boolean cozinha) {
        TipoItem tipo = new TipoItem();
        tipo.setDescricao(descricao);
        tipo.setGorjeta(new BigDecimal(gorjeta));
        tipo.setCozinha(cozinha);
        return tipoItemRepository.save(tipo);
    }

    private void salvarItem(String descricao, String valor, TipoItem tipo) {
        ItemCardapio item = new ItemCardapio();
        item.setDescricao(descricao);
        item.setValorUnitario(new BigDecimal(valor));
        item.setTipo(tipo);
        itemCardapioRepository.save(item);
    }

    private void criarAtendente() {
        boolean existe = usuarioRepository.findAll().stream()
                .anyMatch(u -> u.getTipo() == TipoUsuario.ATENDENTE_BALCAO);
        if (existe) {
            return;
        }
        Usuario atendente = new Usuario();
        atendente.setNome("Atendente de Balcão");
        atendente.setTipo(TipoUsuario.ATENDENTE_BALCAO);
        atendente.setSenha("balcao");
        atendente = usuarioRepository.save(atendente);
        System.out.println(">>> Atendente de balcão de teste: código " + atendente.getId() + ", senha balcao");
    }

}