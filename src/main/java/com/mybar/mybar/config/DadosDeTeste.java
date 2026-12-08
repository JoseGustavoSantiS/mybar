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

// PROVISÓRIO: dados de teste enquanto o cadastro (UC2 a UC5) não existe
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
        criarTiposDeItens();
        criarConfiguracao();
        criarAtendente();
    }

    private void criarUsuarios() {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Usuario garcom = novoUsuario(10L, "João Limão", TipoUsuario.GARCOM, "joao@limao.com", "1234");
        Usuario admin = novoUsuario(1L, "Administrador", TipoUsuario.ADMINISTRADOR, "admin@mybar.com", "9999");

        System.out.println(">>> Garçom de teste: código " + formatarCodigo(garcom.getId()));
        System.out.println(">>> Administrador de teste: código " + formatarCodigo(admin.getId()));
    }

    private void criarAtendente() {
        boolean existe = usuarioRepository.findAll().stream()
                .anyMatch(u -> u.getTipo() == TipoUsuario.ATENDENTE_BALCAO);
        if (existe) {
            return;
        }
        Usuario atendente = novoUsuario(2L, "Atendente de Balcão", TipoUsuario.ATENDENTE_BALCAO,
                "balcao@mybar.com", "2222");
        System.out.println(">>> Atendente de balcão de teste: código " + formatarCodigo(atendente.getId()));
    }

    private Usuario novoUsuario(Long codigo, String nome, TipoUsuario tipo, String email, String senha) {
        if (codigo < 1 || codigo > 9999) {
            throw new IllegalArgumentException("Código deve ter 4 dígitos (0001 a 9999)");
        }
        if (usuarioRepository.existsById(codigo)) {
            throw new IllegalStateException("Já existe usuário com o código " + formatarCodigo(codigo));
        }
        Usuario usuario = new Usuario();
        usuario.setId(codigo);
        usuario.setNome(nome);
        usuario.setTipo(tipo);
        usuario.setEmail(email);
        usuario.setSenha(senha);
        return usuarioRepository.save(usuario);
    }

    // Exibe o código com zeros à esquerda, como no protótipo (ex.: 10 -> 0010)
    private String formatarCodigo(Long codigo) {
        return String.format("%04d", codigo);
    }

    private void criarTiposDeItens() {
        if (tipoItemRepository.count() > 0) {
            return;
        }

        // Categorias de Produtos
        TipoItem bebida = salvarTipo(1L, "Bebida", "10", false);
        TipoItem comida = salvarTipo(2L, "Comida", "20", true);
        TipoItem sobremesa = salvarTipo(3L, "Sobremesa", "30", true);


        if (itemCardapioRepository.count() == 0) {
            // Bebidas (1001 a 1004)
            salvarItem(1001L, "Coca-cola 290ml", "8.00", bebida);
            salvarItem(1002L, "Red Bull", "16.00", bebida);
            salvarItem(1003L, "Suco de laranja 300ml", "9.00", bebida);
            salvarItem(1004L, "Cerveja long neck", "12.00", bebida);

            // Comidas (2001 a 2003)
            salvarItem(2001L, "Filé com fritas", "60.00", comida);
            salvarItem(2002L, "Frango à parmegiana", "45.00", comida);
            salvarItem(2003L, "Porção de batata frita", "25.00", comida);

            // Sobremesas (3001 a 3003)
            salvarItem(3001L, "Pudim de leite", "15.00", sobremesa);
            salvarItem(3002L, "Petit gâteau", "22.00", sobremesa);
            salvarItem(3003L, "Sorvete de flocos", "14.00", sobremesa);

        } else {
            // itens criados antes de existir o tipo
            for (ItemCardapio item : itemCardapioRepository.findAll()) {
                if (item.getTipo() == null) {
                    item.setTipo(identificarTipoLegado(item.getDescricao(), bebida, comida, sobremesa));
                    itemCardapioRepository.save(item);
                }
            }
        }
    }

    // Usado só para itens antigos sem tipo, para escolher a categoria pela descrição
    private TipoItem identificarTipoLegado(String descricao, TipoItem bebida,
                                           TipoItem comida, TipoItem sobremesa) {
        String texto = descricao.toLowerCase();
        if (texto.contains("pudim") || texto.contains("sorvete") || texto.contains("petit")) {
            return sobremesa;
        }
        if (texto.contains("filé") || texto.contains("frango") || texto.contains("batata")) {
            return comida;
        }
        return bebida;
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

   private TipoItem salvarTipo(Long id, String descricao, String gorjeta, boolean cozinha) {
        TipoItem tipo = new TipoItem();
        tipo.setId(id);
        tipo.setDescricao(descricao);
        tipo.setGorjeta(new BigDecimal(gorjeta));
         tipo.setCozinha(cozinha);
        return tipoItemRepository.save(tipo);
}


    private void salvarItem(Long id, String descricao, String valor, TipoItem tipo) {
        ItemCardapio item = new ItemCardapio();
        item.setId(id);
        item.setDescricao(descricao);
        item.setValorUnitario(new BigDecimal(valor));
        item.setTipo(tipo);
        itemCardapioRepository.save(item);
}


}
