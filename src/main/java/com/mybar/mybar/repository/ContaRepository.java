package com.mybar.mybar.repository;

import java.time.LocalDateTime;
import com.mybar.mybar.model.Conta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    boolean existsByCpfAndAbertaTrue(String cpf);

    boolean existsByNumeroAndAbertaTrue(Integer numero);

    @Query("""
            select c from Conta c
            where (:numero is null or c.numero = :numero)
              and (:cpf = '' or c.cpf like concat('%', :cpf, '%'))
              and (:nome = '' or lower(c.nome) like lower(concat('%', :nome, '%')))
              and (:aberta is null or c.aberta = :aberta)
            order by c.nome asc
            """)
    List<Conta> pesquisar(@Param("numero") Integer numero,
                          @Param("cpf") String cpf,
                          @Param("nome") String nome,
                          @Param("aberta") Boolean aberta);
    
    @Query("""
            select c from Conta c
            where c.aberta = false
              and c.dataHoraAbertura >= :inicio
              and c.dataHoraAbertura < :fim
            order by c.dataHoraAbertura asc
            """)
    List<Conta> fechadasNoPeriodo(@Param("inicio") LocalDateTime inicio,
                                  @Param("fim") LocalDateTime fim); 
                                                   
}