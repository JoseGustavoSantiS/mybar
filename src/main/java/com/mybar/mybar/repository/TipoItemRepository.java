package com.mybar.mybar.repository;

import com.mybar.mybar.model.TipoItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoItemRepository extends JpaRepository<TipoItem, Long> { }