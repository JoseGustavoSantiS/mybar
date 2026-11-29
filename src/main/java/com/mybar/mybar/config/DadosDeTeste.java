package com.mybar.mybar.config;

import com.mybar.mybar.model.ItemCardapio;
import com.mybar.mybar.model.TipoUsuario;
import com.mybar.mybar.model.Usuario;
import com.mybar.mybar.repository.ItemCardapioRepository;
import com.mybar.mybar.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DadosDeTeste implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ItemCardapioRepository itemCardapioRepository;

    public DadosDeTeste(UsuarioRepository usuarioRepository,
                        ItemCardapioRepository itemCardapioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.itemCardapioRepository = itemCardapioRepository;
    }

    @Override
    public void run(String... args) {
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

        salvarItem("Coca-cola 290ml", "8.00");
        salvarItem("Filé com fritas", "60.00");
        salvarItem("Red Bull", "16.00");

        System.out.println(">>> Garçom de teste: código " + garcom.getId() + ", senha 1234");
        System.out.println(">>> Administrador de teste: código " + admin.getId() + ", senha admin");
    }

    private void salvarItem(String descricao, String valor) {
        ItemCardapio item = new ItemCardapio();
        item.setDescricao(descricao);
        item.setValorUnitario(new BigDecimal(valor));
        itemCardapioRepository.save(item);
    }
}