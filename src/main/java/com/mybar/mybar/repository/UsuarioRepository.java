package com.mybar.mybar.repository;

import com.mybar.mybar.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findByAtivoTrueOrderByNomeAsc();

    List<Usuario> findByNomeContainingIgnoreCaseAndAtivoTrueOrderByNomeAsc(
            String nome
    );
}
