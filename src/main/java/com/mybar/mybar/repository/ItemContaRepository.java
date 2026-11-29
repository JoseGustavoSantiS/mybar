package com.mybar.mybar.repository;

import com.mybar.mybar.model.ItemConta;
import com.mybar.mybar.model.StatusItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ItemContaRepository extends JpaRepository<ItemConta, Long> {

    @Query("""
            select i from ItemConta i
              join i.conta c
              join i.item it
              left join it.tipo t
            where (:numero is null or c.numero = :numero)
              and (:status is null or i.status = :status)
              and (:cozinha is null or t.cozinha = :cozinha)
              and (:cliente = '' or lower(c.nome) like lower(concat('%', :cliente, '%')))
            order by i.dataHoraPedido asc
            """)
    List<ItemConta> pesquisar(@Param("numero") Integer numero,
                              @Param("status") StatusItem status,
                              @Param("cozinha") Boolean cozinha,
                              @Param("cliente") String cliente);
}