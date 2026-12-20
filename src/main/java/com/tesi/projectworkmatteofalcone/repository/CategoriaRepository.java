package com.tesi.projectworkmatteofalcone.repository;

import com.tesi.projectworkmatteofalcone.entity.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity, Long> {
    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    List<CategoriaEntity> findAllByOrderByNomeAsc();
}
